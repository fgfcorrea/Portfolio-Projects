import sqlite3
from typing import Dict
from abc import ABC, abstractmethod
from datetime import datetime

def get_connection():
    return sqlite3.connect("trading_system.db")


class Asset:
    def __init__(self, symbol: str, name: str, price: float,
                 available_supply: int):
        self.symbol = symbol
        self.name = name
        self.price = price
        self.available_supply = available_supply

    def __str__(self):
        return f'{self.symbol} (NAME: {self.name} | PRICE: {self.price} | SUPPLY: {self.available_supply})'

    def check_availability(self, quantity: int) -> bool:
        return self.available_supply >= quantity and quantity >= 0

    def decrease_quantity(self, quantity: int) -> bool:
        if self.check_availability(quantity):
            self.available_supply -= quantity
            return True
        return False

    def increase_quantity(self, quantity):
        self.available_supply += quantity


class AssetController:

    @staticmethod
    def list_all_assets() -> list:
        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute('SELECT * FROM Assets')
        assets = cursor.fetchall()
        conn.close()

        if not assets:
            return [21, False]

        return "\n".join(
            f'{asset[0]} (NAME: {asset[1]} | PRICE: {asset[2]} | SUPPLY: {asset[3]})'
            for asset in assets)

    @staticmethod
    def remove_asset(symbol: str):
        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute('SELECT * FROM Assets WHERE asset_symbol = ?',
                       (symbol, ))
        asset = cursor.fetchone()

        if not asset:
            return [31, False]

        cursor.execute('SELECT * FROM ClientAssets WHERE asset_symbol = ?',
                       (symbol, ))
        client_assets = cursor.fetchall()

        if client_assets:
            return [31, False]

        cursor.execute('DELETE FROM Assets WHERE asset_symbol = ?', (symbol, ))
        conn.commit()
        conn.close()

        return [11, True, symbol]

    @staticmethod
    def add_asset(symbol: str, name: str, price: float, available_supply: int):
        conn = get_connection()
        cursor = conn.cursor()

        cursor.execute('SELECT * FROM Assets WHERE asset_symbol = ?',
                       (symbol, ))
        if cursor.fetchone():
            conn.close()
            return [11, False]

        cursor.execute(
            'INSERT INTO Assets (asset_symbol, asset_name, price, available_quantity) VALUES (?, ?, ?, ?)',
            (symbol, name, price, available_supply))
        conn.commit()
        conn.close()

        return [11, True]
    
    @staticmethod
    def list_transactions(client_id: int = None, start_date: str = None, end_date: str = None):
        conn = get_connection()
        cursor = conn.cursor()

        query = 'SELECT * FROM Transactions'
        params = []
        conditions = []

        if client_id is not None:
            conditions.append("client_id = ?")
            params.append(client_id)

        if start_date and end_date:
            try:
                # Convert dd-mm-yyyy to yyyy-mm-dd for SQLite comparison
                start = datetime.strptime(start_date, "%d-%m-%Y").strftime("%Y-%m-%d")
                end = datetime.strptime(end_date, "%d-%m-%Y").strftime("%Y-%m-%d")
            except ValueError:
                return [121, "Invalid date format. Use dd-mm-yyyy."]

            conditions.append("DATE(timestamp) BETWEEN ? AND ?")
            params.extend([start, end])

        if conditions:
            query += " WHERE " + " AND ".join(conditions)

        query += " ORDER BY timestamp DESC"
        
        cursor.execute(query, tuple(params))
        transactions = cursor.fetchall()
        conn.close()

        if not transactions:
            return [121, False]

        result_lines = []
        for t in transactions:
            transaction_id, client_id, asset_symbol, tx_type, quantity, price, timestamp = t
            line = (f"ID: {transaction_id} | Client: {client_id} | Asset: {asset_symbol} | "
                    f"Type: {tx_type} | Qty: {quantity} | Price: {price} | Time: {timestamp}")
            result_lines.append(line)

        return "\n".join(result_lines)


class Client(ABC):
    def __init__(self, id):
        self.id = id

    @abstractmethod
    def process_request(self, action: str, params: dict):
        if self.id == 0:
            return Manager(self.id).process_request(action, params)
        else:
            return User(self.id).process_request(action, params)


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
        return f'User {self.id}: (BALANCE: {self.balance} | HOLDINGS: {self.holdings})'

    def buy_asset(self, asset_symbol: str, quantity: int) -> bool:
        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute('SELECT * FROM Assets WHERE asset_symbol = ?', (asset_symbol,))
        asset = cursor.fetchone()

        if not asset:
            return False

        asset_obj = Asset(asset[0], asset[1], asset[2], asset[3])

        if quantity > asset_obj.available_supply:
            return False

        total_price = quantity * asset_obj.price
        if total_price > self.balance:
            return False

        # Update asset and client data
        asset_obj.decrease_quantity(quantity)
        self.balance -= total_price

        cursor.execute(
            'UPDATE Assets SET available_quantity = ? WHERE asset_symbol = ?',
            (asset_obj.available_supply, asset_symbol))

        cursor.execute(
            'SELECT * FROM ClientAssets WHERE client_id = ? AND asset_symbol = ?',
            (self.id, asset_symbol))
        client_asset = cursor.fetchone()

        if client_asset:
            cursor.execute(
                'UPDATE ClientAssets SET quantity = quantity + ? WHERE client_id = ? AND asset_symbol = ?',
                (quantity, self.id, asset_symbol))
        else:
            cursor.execute(
                'INSERT INTO ClientAssets (client_id, asset_symbol, quantity) VALUES (?, ?, ?)',
                (self.id, asset_symbol, quantity))

        cursor.execute('UPDATE Clients SET balance = ? WHERE client_id = ?', (self.balance, self.id))

        # ✅ Insert transaction record
        cursor.execute(
            'INSERT INTO Transactions (client_id, asset_symbol, type, quantity, price) VALUES (?, ?, ?, ?, ?)',
            (self.id, asset_symbol, 'BUY', quantity, asset_obj.price))

        conn.commit()
        conn.close()

        return True

    def sell_asset(self, asset_symbol: str, quantity: int) -> bool:
        conn = get_connection()
        cursor = conn.cursor()

        cursor.execute(
            'SELECT * FROM ClientAssets WHERE client_id = ? AND asset_symbol = ?',
            (self.id, asset_symbol))
        client_asset = cursor.fetchone()

        if not client_asset or client_asset[2] < quantity:
            return False

        cursor.execute('SELECT * FROM Assets WHERE asset_symbol = ?', (asset_symbol,))
        asset = cursor.fetchone()

        if not asset:
            return False

        asset_obj = Asset(asset[0], asset[1], asset[2], asset[3])

        asset_obj.increase_quantity(quantity)
        total_price = quantity * asset_obj.price
        self.balance += total_price

        cursor.execute(
            'UPDATE ClientAssets SET quantity = quantity - ? WHERE client_id = ? AND asset_symbol = ?',
            (quantity, self.id, asset_symbol))

        if client_asset[2] - quantity == 0:
            cursor.execute(
                'DELETE FROM ClientAssets WHERE client_id = ? AND asset_symbol = ?',
                (self.id, asset_symbol))

        cursor.execute(
            'UPDATE Assets SET available_quantity = ? WHERE asset_symbol = ?',
            (asset_obj.available_supply, asset_symbol))

        cursor.execute('UPDATE Clients SET balance = ? WHERE client_id = ?', (self.balance, self.id))

        # ✅ Insert transaction record
        cursor.execute(
            'INSERT INTO Transactions (client_id, asset_symbol, type, quantity, price) VALUES (?, ?, ?, ?, ?)',
            (self.id, asset_symbol, 'SELL', quantity, asset_obj.price))

        conn.commit()
        conn.close()

        return True

    def deposit(self, amount):
        if amount < 0:
            return [101, False]
        self.balance += amount

        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute('UPDATE Clients SET balance = ? WHERE client_id = ?', (self.balance, self.id))
        conn.commit()
        conn.close()

        return [101, True]

    def withdraw(self, amount):
        if self.balance < amount:
            return [111, False]
        self.balance -= amount

        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute('UPDATE Clients SET balance = ? WHERE client_id = ?', (self.balance, self.id))
        conn.commit()
        conn.close()

        return [111, True]

    def process_request(self, action: str, params: dict):
        if action == 'GET_ALL_ASSETS':
            return AssetController.list_all_assets()

        elif action == 'GET_ASSETS_BALANCE':
            conn = get_connection()
            cursor = conn.cursor()
            # Get latest balance
            cursor.execute('SELECT balance FROM Clients WHERE client_id = ?', (self.id,))
            row = cursor.fetchone()
            balance = row[0] if row else 0.0

            # Get latest holdings
            cursor.execute('SELECT asset_symbol, quantity FROM ClientAssets WHERE client_id = ?', (self.id,))
            holdings = {row[0]: row[1] for row in cursor.fetchall()}

            conn.close()

            return f'User {self.id}: (BALANCE: {balance} | HOLDINGS: {holdings})'

        elif action == 'BUY':
            quantity = params.get('quantity')
            symbol = params.get('symbol')
            if not isinstance(quantity, int) or not isinstance(symbol, str):
                return [71, False]
            return [71, self.buy_asset(symbol, quantity)]

        elif action == 'SELL':
            quantity = params.get('quantity')
            symbol = params.get('symbol')
            if not isinstance(quantity, int) or not isinstance(symbol, str):
                return [81, False]
            return [81, self.sell_asset(symbol, quantity)]

        elif action == 'DEPOSIT':
            amount = params.get('amount')
            if not (isinstance(amount, float) or isinstance(amount, int)):
                return [101, False]
            return self.deposit(float(amount))

        elif action == 'WITHDRAW':
            amount = params.get('amount')
            if not (isinstance(amount, float) or isinstance(amount, int)):
                return [111, False]
            return self.withdraw(float(amount))

        else:
            return [111, False]


class Manager(Client):
    def __init__(self, user_id: int):
        super().__init__(user_id)

    def process_request(self, action: str, params: dict):
        if action == 'GET_ALL_ASSETS':
            return AssetController.list_all_assets()

        if action == 'ADD_ASSET':
            return AssetController.add_asset(
                params['symbol'],
                params['name'],
                params['price'],
                params['quantity'],
            )

        if action == 'REMOVE_ASSET':
            return AssetController.remove_asset(params['symbol'])
    
        elif action == 'TRANSACTIONS':
            return AssetController.list_transactions( **params)


class ClientController:
    clients: Dict[int, Client] = {0: Manager(0)}

    @staticmethod
    def get_or_create_client(client_id: int) -> Client:
        if client_id not in ClientController.clients:
            if client_id == 0:
                ClientController.clients[client_id] = Manager(client_id)
            else:
                conn = get_connection()
                cursor = conn.cursor()

                cursor.execute("SELECT balance FROM Clients WHERE client_id = ?", (client_id,))
                result = cursor.fetchone()

                if result:
                    balance = result[0]
                else:
                    balance = 0.0
                    cursor.execute("INSERT INTO Clients (client_id, balance) VALUES (?, ?)", (client_id, balance))
                    conn.commit()

                cursor.execute("SELECT asset_symbol, quantity FROM ClientAssets WHERE client_id = ?", (client_id,))
                holdings = {row[0]: row[1] for row in cursor.fetchall()}

                conn.close()
                ClientController.clients[client_id] = User(client_id, balance, holdings)

        return ClientController.clients[client_id]

    @staticmethod
    def process_request(client_id: int, action: str, params: dict):
        client = ClientController.get_or_create_client(client_id)
        return client.process_request(action, params)