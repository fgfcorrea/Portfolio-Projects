import time
import socket
from flask import Flask, request, jsonify
from coincenter_skel import ListSkeleton
from kazoo.client import KazooClient
from database import initialize_db  # adjust name if needed

initialize_db()

app = Flask(__name__)
controller = ListSkeleton()


def is_zookeeper_running(host='127.0.0.1', port=2181):
    try:
        with socket.create_connection((host, port), timeout=1):
            print("ZooKeeper is running.")
            return True
    except OSError:
        print("ZooKeeper is NOT running.")
        return False


def wait_for_zookeeper(host='127.0.0.1', port=2181, timeout=10):
    print("Waiting for ZooKeeper to become available...")
    start = time.time()
    while time.time() - start < timeout:
        if is_zookeeper_running(host, port):
            print("ZooKeeper is ready.")
            return
        time.sleep(0.5)
    raise RuntimeError("ZooKeeper not available")


# Wait until ZooKeeper is up
wait_for_zookeeper()

# Initialize Kazoo client
zk = KazooClient(hosts='127.0.0.1:2181')
zk.start()
zk.ensure_path("/assets")


@app.route("/assets", methods=["GET"])
def get_all_assets():
    resp = controller.processMessage([20])
    return jsonify(resp)


@app.route("/assets", methods=["POST"])
def add_asset():
    data = request.get_json()
    client_id = data.get("client_id")
    msg = [
        10, data["symbol"], data["name"], data["price"], data["quantity"],
        client_id
    ]
    resp = controller.processMessage(msg)
    try:
        zk.ensure_path("/new_assets")
        zk.set("/new_assets", f"{data['symbol']} added".encode())
    except Exception as e:
        print("ZooKeeper update failed:", e)
    return jsonify(resp)


@app.route("/assets/<string:symbol>", methods=["DELETE"])
def remove_asset(symbol):
    data = request.get_json() or {}
    client_id = data.get("client_id")
    msg = [30, symbol, client_id]
    resp = controller.processMessage(msg)
    return jsonify(resp)


@app.route("/assets/transactions", methods=["GET"])
def get_client_transactions():
    client_id = request.args.get("client_id")
    start_date = request.args.get("start_date")
    end_date = request.args.get("end_date")
    msg = [120, start_date, end_date, client_id]
    print('Received transaction request')
    resp = controller.processMessage(msg)
    return jsonify(resp)


@app.route("/clients/<int:client_id>/assets", methods=["GET"])
def get_client_assets(client_id):
    msg = [60, client_id]
    resp = controller.processMessage(msg)
    return jsonify(resp)


@app.route("/clients/<int:client_id>/buy", methods=["POST"])
def buy_asset(client_id):
    data = request.get_json()
    msg = [70, data["symbol"], data["quantity"], client_id]
    resp = controller.processMessage(msg)
    return jsonify(resp)


@app.route("/clients/<int:client_id>/sell", methods=["POST"])
def sell_asset(client_id):
    data = request.get_json()
    msg = [80, data["symbol"], data["quantity"], client_id]
    resp = controller.processMessage(msg)
    return jsonify(resp)


@app.route("/clients/<int:client_id>/deposit", methods=["POST"])
def deposit(client_id):
    data = request.get_json()
    msg = [100, data["amount"], client_id]
    resp = controller.processMessage(msg)
    return jsonify(resp)


@app.route("/clients/<int:client_id>/withdraw", methods=["POST"])
def withdraw(client_id):
    data = request.get_json()
    msg = [110, data["amount"], client_id]
    resp = controller.processMessage(msg)
    return jsonify(resp)


@app.route("/ping")
def ping():
    return "PONG"


@app.teardown_appcontext
def shutdown(exception=None):
    if zk:
        zk.stop()
        zk.close()


if __name__ == "__main__":
    app.run(port=5000, debug=True)