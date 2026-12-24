"""Single-device USB relay. Only the host process reads GROQ_API_KEY."""
import json
import os
import subprocess
import time
import urllib.request
import urllib.error
import uuid

PACKAGE = "com.aziz.ai.groq"
MODEL = "qwen/qwen3.6-27b"


def generate(prompt):
    payload = json.dumps({
        "model": MODEL,
        "messages": [
            {"role": "system", "content": "Reply concisely in the user's language. You cannot access the phone or perform tasks."},
            {"role": "user", "content": prompt},
        ],
        "reasoning_format": "hidden",
        "max_completion_tokens": 1600,
    }).encode()
    req = urllib.request.Request(
        "https://api.groq.com/openai/v1/chat/completions", data=payload,
        headers={"Content-Type": "application/json", "User-Agent": "AZIZ-AI/0.1.2",
                 "Authorization": "Bearer " + os.environ["GROQ_API_KEY"].strip()})
    with urllib.request.urlopen(req, timeout=50) as response:
        result = json.load(response)
    choice = result["choices"][0]
    answer = choice["message"]["content"]
    if choice["finish_reason"] != "stop" or not answer or not answer.strip():
        raise ValueError("Incomplete answer")
    if "</think>" in answer:
        answer = answer.rsplit("</think>", 1)[-1]
    if "<think>" in answer or not answer.strip():
        raise ValueError("Missing final answer")
    return answer.strip()


def adb(*args, data=None):
    mode = ["exec-out"] if data is None else ["shell", "-T"]
    # Keep the host API credential out of adb and any daemon it starts.
    env = {k: v for k, v in os.environ.items() if k not in {"GROQ_API_KEY", "OPENAI_API_KEY"}}
    return subprocess.run(["adb", *mode, "run-as", PACKAGE, *args], input=data,
                          capture_output=True, timeout=40, check=True, env=env).stdout


def serve():
    if not os.environ.get("GROQ_API_KEY", "").strip():
        raise SystemExit("GROQ_API_KEY is missing")
    if not adb("id").startswith(b"uid="):
        raise SystemExit("Install AZIZ AI USB Debug on a single authorized device")
    print("USB relay ready", MODEL, flush=True)
    last_id = None
    last_call = 0.0
    while True:
        time.sleep(1)
        raw = adb("cat", "cache/aziz-request.json")
        if not raw.startswith(b"{") or len(raw) > 65536:
            continue
        try:
            request = json.loads(raw)
            key = str(uuid.UUID(request["id"]))
            prompt = request["text"]
            if key == last_id or not isinstance(prompt, str) or not 0 < len(prompt) <= 4000:
                continue
            if abs(time.time() - request["created"]) > 120:
                continue
        except (KeyError, TypeError, ValueError, AttributeError):
            continue
        last_id = key
        output = {"id": key}
        try:
            if time.monotonic() - last_call < 2:
                raise ValueError("Too frequent")
            last_call = time.monotonic()
            output["answer"] = generate(prompt)
            print("Groq response received", flush=True)
        except urllib.error.HTTPError as exc:
            print("Groq HTTP", exc.code, flush=True)
            output["error"] = exc.code
            try:
                if json.load(exc).get("error", {}).get("code") == "credit_balance_exhausted":
                    output["code"] = "credit_balance_exhausted"
            except (ValueError, AttributeError):
                pass
        except (OSError, ValueError, KeyError, IndexError, TypeError):
            print("No response", flush=True)
            output["error"] = 0
        # Never place a user message or model output on a command line.
        path = "cache/aziz-reply-" + key
        adb("tee", path + ".tmp", data=json.dumps(output).encode())
        adb("mv", path + ".tmp", path)


if __name__ == "__main__":
    try:
        serve()
    except KeyboardInterrupt:
        pass
    except (subprocess.SubprocessError, OSError):
        raise SystemExit("Check the USB connection, adb and device authorization")
