import requests

class Stub:
    def __init__(self, ID, HOST, PORT):
        self.id = int(ID)
        self.base_url = f"http://{HOST}:{PORT}"

    def connect(self):
        try:
            response = requests.get(f"{self.base_url}/ping")
            return response.text
        except requests.ConnectionError:
            return "Connection failed"

    def add_asset(self, commandSplit, _):
        data = {
            "symbol": commandSplit[1],
            "name": commandSplit[2],
            "price": float(commandSplit[3]),
            "quantity": int(commandSplit[4]),
            "client_id": self.id       # always admin
        }
        # Always use manager (id 0) for admin actions
        response = requests.post(f"{self.base_url}/assets", json=data)
        return response.json()

    def get_all_assets(self, *_):
        response = requests.get(f"{self.base_url}/assets")
        return response.json()

    def remove_asset(self, commandSplit, _):
        symbol = commandSplit[1]
        response = requests.delete(f"{self.base_url}/assets/{symbol}",json={"client_id": self.id})
        return response.json()
    
    def transactions(self, commandSplit, _):
        params = {
            "client_id": self.id,
            "start_date" : commandSplit[1],  # "15-05-2025"
            "end_date": commandSplit[2] # "20-05-2025"
        }
        response = requests.get(f"{self.base_url}/assets/transactions",params=params)
        return response.json()

    def get_assets_balance(self, *_):
        response = requests.get(f"{self.base_url}/clients/{self.id}/assets")
        return response.json()

    def deposit(self, commandSplit, _):
        data = {"amount": float(commandSplit[1])}
        response = requests.post(f"{self.base_url}/clients/{self.id}/deposit", json=data)
        return response.json()

    def withdraw(self, commandSplit, _):
        data = {"amount": float(commandSplit[1])}
        response = requests.post(f"{self.base_url}/clients/{self.id}/withdraw", json=data)
        return response.json()

    def buy(self, commandSplit, _):
        data = {
            "symbol": commandSplit[1],
            "quantity": int(commandSplit[2])
        }
        response = requests.post(f"{self.base_url}/clients/{self.id}/buy", json=data)
        return response.json()

    def sell(self, commandSplit, _):
        data = {
            "symbol": commandSplit[1],
            "quantity": int(commandSplit[2])
        }
        response = requests.post(f"{self.base_url}/clients/{self.id}/sell", json=data)
        return response.json()

    def exit(self, *_):
        return {"message": "Disconnected"}

    def close(self):
        pass