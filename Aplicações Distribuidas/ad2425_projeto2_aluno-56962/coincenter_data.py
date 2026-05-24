"""
Aplicações Distribuídas - Projeto 1 - coincenter_data.py
Números de aluno: 56962
"""
from typing import Dict, List
from abc import ABC, abstractmethod


class Asset:

    def __init__(self, symbol: str, name: str, price: float,
                 available_supply: int):
        self.symbol = symbol
        self.name = name
        self.price = price
        self.available_supply = available_supply

    def __str__(self):
        return self.symbol + ' (NAME: ' + self.name + ' | PRICE: ' + str(
            self.price) + ' | SUPPLY: ' + str(self.available_supply) + ')'

    def check_availability(self, quantity: int) -> bool:
        if self.available_supply >= quantity and quantity >= 0:
            return True
        return False

    def decrease_quntity(self, quantity: int) -> bool:
        if self.check_availability(quantity) == True:
            self.available_supply -= quantity
            return True
        return False

    def increase_quntity(self, quantity):
        self.available_supply += quantity


class AssetController:
    assets: List[Asset] = []

    @staticmethod
    def list_all_assets() -> list:
        if not AssetController.assets:
            return [21, False]
        return "\n".join(str(asset) for asset in AssetController.assets)

    @staticmethod
    def remove_asset(symbol: str):
        asset_exists = any(asset.symbol == symbol
                           for asset in AssetController.assets)
        if not asset_exists:
            return [31, False]
        for client in ClientController.clients.values():
            if isinstance(client, User):
                if symbol in client.holdings:
                    return [31, False]
        AssetController.assets = [
            asset for asset in AssetController.assets if asset.symbol != symbol
        ]
        return [11, True, symbol]

    @staticmethod
    def add_asset(symbol: str, name: str, price: float, available_supply: int):
        if any(asset.symbol == symbol for asset in AssetController.assets):
            return [11, False]
        asset = Asset(symbol, name, price, available_supply)
        AssetController.assets.append(asset)
        return [11, True]


class Client(ABC):

    def __init__(self, id):
        self.id = id

    @abstractmethod
    def process_request(self, request):
        if self.id == 0:
            return Manager(self.id).process_request(request)
        else:
            return User(self.id).process_request(request)


class User(Client):

    def __init__(self,
                 user_id,
                 balance: float = 0,
                 holdings: Dict[str, int] = None):
        if holdings is None:
            holdings = {}
        super().__init__(user_id)
        self.balance = balance
        self.holdings = holdings

    def __str__(self):
        return  'User ' + str(self.id) + ': (BALANCE: ' + str(
            self.balance) + ' | HOLDINGS: ' + str(self.holdings) + ')'

    def buy_asset(self, asset_symbol: str, quantity: int) -> bool:
        for asset in AssetController.assets:
            print(str(asset.symbol))
            if str(asset.symbol) == asset_symbol:
                if quantity > asset.available_supply:
                    print('Not enough coin available for your request.')
                    return False
                if (quantity * asset.price) > self.balance:
                    print('Not enough money.')
                    return False
                asset.decrease_quntity(quantity)
                self.balance -= quantity * asset.price
                if asset.symbol not in self.holdings:
                    self.holdings[asset.symbol] = 0
                self.holdings[asset.symbol] += quantity
                return True
        print('Coin not found.')
        return False

    def sell_asset(self, asset_symbol: str, quantity: int) -> bool:
        if asset_symbol not in self.holdings or self.holdings[
                asset_symbol] < quantity:
            return False
        for asset in AssetController.assets:
            if asset.symbol == asset_symbol:
                asset.increase_quntity(quantity)
                self.balance += quantity * asset.price
                self.holdings[asset_symbol] -= quantity
                if self.holdings[asset_symbol] == 0:
                    del self.holdings[asset_symbol]
                return True
        return False

    def deposit(self, amount):
        if amount < 0:
            return [101, False]  
        self.balance += amount
        return [101,True]

    def withdraw(self, amount):
        if self.balance < amount:
            return [111,False]
        self.balance -= amount
        return [111,True]

    def process_request(self, request) :
        msg_split = request.split(";")
        action = msg_split[0]
        print(action)
        if action == 'GET_ALL_ASSETS':
            return AssetController.list_all_assets()

        elif action == 'GET_ASSETS_BALANCE':
            return self.__str__()

        elif action == 'BUY':
            try:
                amount = int(
                    msg_split[2])  # Try converting the amount to a float
            except ValueError:
                return [71,False]
            return [71,self.buy_asset(msg_split[1], amount)]

        elif action == 'SELL':
            try:
                amount = int(
                    msg_split[2])  # Try converting the amount to a float
            except ValueError:
                return [81,False]
            return [81,self.sell_asset(msg_split[1], amount)]

        elif action == 'DEPOSIT':
            try:
                amount = float(
                    msg_split[1])  # Try converting the amount to a float
            except ValueError:
                return [101,False]

            return self.deposit(amount)

        elif action == 'WITHDRAW':
            try:
                amount = float(
                    msg_split[1])  # Try converting the amount to a float
            except ValueError:
                return [111,False]
            return self.withdraw(amount)
        else:
            return [111,False]


class Manager(Client):

    def __init__(self, user_id):
        super().__init__(user_id)

    def process_request(self, request):
        msg_split = request.split(";")
        action = msg_split[0]
        if action == 'GET_ALL_ASSETS' and len(msg_split) < 3:
            return AssetController.list_all_assets()

        elif action == 'ADD_ASSET':
            try:
                price = float(
                    msg_split[3])  # Try converting the amount to a float
            except ValueError:
                return [11,False]
            try:
                amount = int(
                    msg_split[4])  # Try converting the amount to a float
            except ValueError:
                return [11,False]
            return AssetController.add_asset(msg_split[1], msg_split[2], price,
                                             amount)

        elif action == 'REMOVE_ASSET':
            return AssetController.remove_asset(msg_split[1])
        else:
            return [31,False]


class ClientController:
    clients: Dict[int, Client] = {0: Manager(0)}

    @staticmethod
    def process_request(request: str) -> str:
        ### código ###
        msg_split = request.split(";")
        client_id = int(msg_split[-1])
        if client_id not in ClientController.clients:
            if client_id == 0:
                ClientController.clients[client_id] = Manager(client_id)
            else:
                ClientController.clients[client_id] = User(client_id)

        return ClientController.clients[client_id].process_request(request)
