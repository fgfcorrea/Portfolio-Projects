import pickle
from coincenter_data import *


class ListSkeleton:

    def __init__(self):

        self.data = ClientController()

    def processMessage(self, msg):

        print('COMMAND: ', msg)

        if msg[0] == 10:
            msg[0] = 'ADD_ASSET'
            request_str = ";".join(map(str,
                                       msg))  # Convert list to a proper string
            resp = self.data.process_request(request_str)  # Pass as string

        if msg[0] == 20:
            msg[0] = 'GET_ALL_ASSETS'
            request_str = ";".join(map(str,
                                       msg))  # Convert list to a proper string
            resp = self.data.process_request(request_str)  # Pass as string

        if msg[0] == 30:
            msg[0] = 'REMOVE_ASSET'
            request_str = ";".join(map(str,
                                       msg))  # Convert list to a proper string
            resp = self.data.process_request(request_str)  # Pass as string

        if msg[0] == 40:
            resp = [41, True]
            return resp

        if msg[0] == 50:
            msg[0] = 'GET_ALL_ASSETS'
            request_str = ";".join(map(str,
                                       msg))  # Convert list to a proper string
            resp = self.data.process_request(request_str)  # Pass as string
        if msg[0] == 60:
            msg[0] = 'GET_ASSETS_BALANCE'
            request_str = ";".join(map(str,
                                       msg))  # Convert list to a proper string
            resp = self.data.process_request(request_str)  # Pass as string
            
        if msg[0] == 70:
            msg[0] = 'BUY'
            request_str = ";".join(map(str,
                                       msg))  # Convert list to a proper string
            resp = self.data.process_request(request_str)  # Pass as string

        if msg[0] == 80:
            msg[0] = 'SELL'
            request_str = ";".join(map(str,
                                       msg))  # Convert list to a proper string
            resp = self.data.process_request(request_str)  # Pass as string
        

        if msg[0] == 90:
            resp = [91, True]
            return resp

        if msg[0] == 100:
            msg[0] = 'DEPOSIT'
            request_str = ";".join(map(str,
                                       msg))  # Convert list to a proper string
            resp = self.data.process_request(request_str)  # Pass as string

        if msg[0] == 110:
            msg[0] = 'WITHDRAW'
            request_str = ";".join(map(str,
                                       msg))  # Convert list to a proper string
            resp = self.data.process_request(request_str)  # Pass as string

        print('RESPONSE:', resp)
        return resp

    # metodos auxiliares
