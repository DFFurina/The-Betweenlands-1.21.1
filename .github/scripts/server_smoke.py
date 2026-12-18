import socket
import struct
import sys
import time

HOST = "127.0.0.1"
PORT = 25575
PASSWORD = "tbltest"


class Rcon:
    def __init__(self, host, port, password, timeout=15):
        self.sock = socket.create_connection((host, port), timeout=timeout)
        self.sock.settimeout(timeout)
        self.rid = 0
        self._send(3, password)
        self._recv()

    def _send(self, ptype, body):
        self.rid += 1
        payload = struct.pack("<ii", self.rid, ptype) + body.encode("utf-8") + b"\x00\x00"
        self.sock.sendall(struct.pack("<i", len(payload)) + payload)

    def _read_exact(self, n):
        buf = b""
        while len(buf) < n:
            chunk = self.sock.recv(n - len(buf))
            if not chunk:
                raise RuntimeError("connection closed")
            buf += chunk
        return buf

    def _recv(self):
        (length,) = struct.unpack("<i", self._read_exact(4))
        data = self._read_exact(length)
        return data[8:-2].decode("utf-8", errors="replace")

    def cmd(self, command):
        self._send(2, command)
        return self._recv()

    def close(self):
        self.sock.close()


def connect():
    for _ in range(30):
        try:
            return Rcon(HOST, PORT, PASSWORD)
        except OSError:
            time.sleep(2)
    raise RuntimeError("rcon not reachable")


def run_tests():
    rcon = connect()
    failures = []

    def expect(label, command, needle):
        out = rcon.cmd(command).strip()
        ok = needle in out
        print(f"[{'ok' if ok else 'FAIL'}] {label}: {out[:200]}")

        if not ok:
            failures.append(label)

        return out

    expect("force-load chunk", "forceload add 0 0", "Marked chunk")
    time.sleep(2)

    expect("set weedwood_log", "setblock 0 80 0 thebetweenlands:weedwood_log", "Changed the block")
    expect("set betweenstone", "setblock 1 80 0 thebetweenlands:betweenstone", "Changed the block")
    expect("set diagonal_energy_barrier", "setblock 2 80 0 thebetweenlands:diagonal_energy_barrier", "Changed the block")
    expect("set rope", "setblock 3 80 0 thebetweenlands:rope", "Changed the block")
    expect("set caving_rope_light", "setblock 4 80 0 thebetweenlands:caving_rope_light", "Changed the block")
    expect("set energy_barrier", "setblock 5 80 0 thebetweenlands:energy_barrier", "Changed the block")

    for entity in ("boulder_sprite", "giant_toad", "swamp_hag", "draeton"):
        expect(f"summon {entity}", f"summon thebetweenlands:{entity} 8 85 0", "Summoned new")

    expect("draeton has data", "data get entity @e[type=thebetweenlands:draeton,limit=1] Pos", "entity data")
    expect("boulder sprite has health", "data get entity @e[type=thebetweenlands:boulder_sprite,limit=1] Health", "entity data")

    time.sleep(5)

    expect("draeton still alive", "data get entity @e[type=thebetweenlands:draeton,limit=1] Pos", "entity data")
    expect("boulder sprite still alive", "data get entity @e[type=thebetweenlands:boulder_sprite,limit=1] Health", "entity data")
    expect("toad still alive", "data get entity @e[type=thebetweenlands:giant_toad,limit=1] Pos", "entity data")
    expect("hag still alive", "data get entity @e[type=thebetweenlands:swamp_hag,limit=1] Pos", "entity data")

    rcon.close()

    if failures:
        print("FAILED:", ", ".join(failures))
        raise SystemExit(1)

    print("all server smoke tests passed")


def stop_server():
    try:
        rcon = connect()
        rcon.cmd("stop")
        rcon.close()
        print("stop sent")
    except Exception as exc:
        print(f"stop failed: {exc}")


if __name__ == "__main__":
    if "--stop" in sys.argv:
        stop_server()
    else:
        run_tests()
