"""Envia um .aab ao teste interno do Google Play, só com a biblioteca padrão.

Autentica por login federado (token OIDC do GitHub), sem arquivo de chave.
Uso: play_upload.py <pacote> <arquivo.aab>
"""

import json
import os
import sys
import urllib.error
import urllib.request

API = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications"
UPLOAD = "https://androidpublisher.googleapis.com/upload/androidpublisher/v3/applications"


class ApiError(Exception):
    pass


def call(method, url, token=None, body=None, data=None):
    headers = {}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    if body is not None:
        data = json.dumps(body).encode()
        headers["Content-Type"] = "application/json"
    elif data is not None:
        headers["Content-Type"] = "application/octet-stream"
    request = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(request, timeout=600) as response:
            return json.loads(response.read() or b"{}")
    except urllib.error.HTTPError as error:
        path = url.split("?")[0]
        raise ApiError(f"{method} {path}: {error.code} {error.read().decode(errors='replace')}")


def access_token():
    provider = os.environ["GCP_WORKLOAD_IDENTITY_PROVIDER"]
    account = os.environ["GCP_SERVICE_ACCOUNT"]
    github = call(
        "GET",
        os.environ["ACTIONS_ID_TOKEN_REQUEST_URL"]
        + f"&audience=https://iam.googleapis.com/{provider}",
        os.environ["ACTIONS_ID_TOKEN_REQUEST_TOKEN"],
    )["value"]
    federated = call(
        "POST",
        "https://sts.googleapis.com/v1/token",
        body={
            "grantType": "urn:ietf:params:oauth:grant-type:token-exchange",
            "audience": f"//iam.googleapis.com/{provider}",
            "scope": "https://www.googleapis.com/auth/cloud-platform",
            "requestedTokenType": "urn:ietf:params:oauth:token-type:access_token",
            "subjectTokenType": "urn:ietf:params:oauth:token-type:jwt",
            "subjectToken": github,
        },
    )["access_token"]
    return call(
        "POST",
        "https://iamcredentials.googleapis.com/v1/projects/-/serviceAccounts/"
        f"{account}:generateAccessToken",
        federated,
        body={"scope": ["https://www.googleapis.com/auth/androidpublisher"]},
    )["accessToken"]


def publish(token, package, bundle, status):
    edit = call("POST", f"{API}/{package}/edits", token, body={})["id"]
    with open(bundle, "rb") as file:
        code = call(
            "POST",
            f"{UPLOAD}/{package}/edits/{edit}/bundles?uploadType=media",
            token,
            data=file.read(),
        )["versionCode"]
    call(
        "PUT",
        f"{API}/{package}/edits/{edit}/tracks/internal",
        token,
        body={"track": "internal", "releases": [{"versionCodes": [str(code)], "status": status}]},
    )
    call("POST", f"{API}/{package}/edits/{edit}:commit", token)
    return code


def main():
    package, bundle = sys.argv[1:3]
    token = access_token()
    try:
        code = publish(token, package, bundle, "completed")
        print(f"Versão {code} publicada no teste interno.")
    except ApiError as error:
        # Enquanto o app é um rascunho no Console, o Play só aceita versões em rascunho.
        message = str(error).lower()
        # O Play não reconhece o pacote antes do primeiro envio manual.
        if "package not found" in message:
            print(
                "::warning::O Play ainda não conhece o pacote. Baixe o .aab dos artefatos "
                "desta execução e faça o primeiro envio no Play Console, em Teste interno."
            )
            return
        if "draft app" not in message:
            raise
        code = publish(token, package, bundle, "draft")
        print(
            f"::warning::Versão {code} enviada como rascunho: o app ainda não foi aprovado. "
            "Publique-a no Play Console, em Teste interno."
        )


if __name__ == "__main__":
    main()
