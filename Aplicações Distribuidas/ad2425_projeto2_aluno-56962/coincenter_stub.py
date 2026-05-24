import socket as s
from net_client import *


class Stub:

    def __init__(self, ID, HOST, PORT):
        self.net_client = NetClient(ID, HOST, PORT)

    def connect(self):
        return self.net_client.connect()

    def exit(self, comandSplit, id_participant):
        message_sent = self.format("EXIT", comandSplit, id_participant)
        print('MESSAGE SENT: ', message_sent)
        self.net_client.send(message_sent)
        return self.net_client.recv()

    def add_asset(self, comandSplit, id_participant):
        message_sent = self.format("ADD_ASSET", comandSplit, id_participant)
        print('MESSAGE SENT: ', message_sent)
        self.net_client.send(message_sent)
        return self.net_client.recv()

    def get_all_assets(self, comandSplit, id_participant):
        message_sent = self.format("GET_ALL_ASSETS", comandSplit,
                                   id_participant)
        print('MESSAGE SENT: ', message_sent)
        self.net_client.send(message_sent)
        return self.net_client.recv()

    def remove_asset(self, comandSplit, id_participant):
        message_sent = self.format("REMOVE_ASSET", comandSplit, id_participant)
        print('MESSAGE SENT: ', message_sent)
        self.net_client.send(message_sent)
        return self.net_client.recv()
        
    def get_assets_balance(self, comandSplit, id_participant):
        message_sent = self.format("GET_ASSETS_BALANCE", comandSplit, id_participant)
        print('MESSAGE SENT: ', message_sent)
        self.net_client.send(message_sent)
        return self.net_client.recv()

    def deposit(self, comandSplit, id_participant):
        message_sent = self.format("DEPOSIT", comandSplit, id_participant)
        print('MESSAGE SENT: ', message_sent)
        self.net_client.send(message_sent)
        return self.net_client.recv()
        
    def withdraw(self, comandSplit, id_participant):
        message_sent = self.format("WITHDRAW", comandSplit, id_participant)
        print('MESSAGE SENT: ', message_sent)
        self.net_client.send(message_sent)
        return self.net_client.recv()
        
    def buy(self, comandSplit, id_participant):
        message_sent = self.format("BUY", comandSplit, id_participant)
        print('MESSAGE SENT: ', message_sent)
        self.net_client.send(message_sent)
        return self.net_client.recv()
        
    def sell(self, comandSplit, id_participant):
        message_sent = self.format("SELL", comandSplit, id_participant)
        print('MESSAGE SENT: ', message_sent)
        self.net_client.send(message_sent)
        return self.net_client.recv()

    def format(self, request, commandSplit, id_participant=None):
        if request == "ADD_ASSET":
            commandSplit[0] = 10
            
        elif request == "GET_ALL_ASSETS" and id_participant == '0':
            commandSplit[0] = 20
            
        elif request == "REMOVE_ASSET":
            commandSplit[0] = 30

        elif (request == "EXIT" and id_participant == '0'):
            commandSplit[0] = 40
            
        elif request == "GET_ALL_ASSETS" and id_participant != '0':
            commandSplit[0] = 50
            
        elif request == "GET_ASSETS_BALANCE":
            commandSplit[0] = 60

        elif request == "BUY":
            commandSplit[0] = 70

        elif request == "SELL":
            commandSplit[0] = 80

        elif (request == "EXIT" and id_participant != '0'):
            commandSplit[0] = 90

        elif request == "DEPOSIT":
            commandSplit[0] = 100
            
        elif request == "WITHDRAW":
            commandSplit[0] = 110

        commandSplit.append(id_participant)
        return commandSplit

    def close(self):
        self.net_client.close()
