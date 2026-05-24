from coincenter_data import ClientController

class ListSkeleton:
    # code → action
    command_map = {
        10: 'ADD_ASSET',
        20: 'GET_ALL_ASSETS',
        30: 'REMOVE_ASSET',
        40: 'EXIT',
        60: 'GET_ASSETS_BALANCE',
        70: 'BUY',
        80: 'SELL',
        90: 'EXIT',
        100: 'DEPOSIT',
        110: 'WITHDRAW',
        120: 'TRANSACTIONS'
    }

    # names for each command’s positional params
    command_params = {
        10: ['symbol','name','price','quantity'],
        20: [],
        30: ['symbol'],
        40: [],
        60: [],
        70: ['symbol','quantity'],
        80: ['symbol','quantity'],
        90: [],
        100:['amount'],
        110:['amount'],
        120:['start_date','end_date']
    }

    def processMessage(self, msg):
        print('COMMAND:', msg)
        # 1) Extract
        code = msg[0]
        action = self.command_map.get(code)
        if action is None:
            return [0, False]

        # 2) client_id is always last
        client_id = int(msg[-1])
        
        # 3) all other entries between code and id are parameter values
        values    = msg[1:-1]

        # 4) enforce admin-only
        if action in ('ADD_ASSET','REMOVE_ASSET','TRANSACTIONS') and client_id != 0:
            return [0, False]
        
        # 5) build params
        names = self.command_params.get(code, [])
        params = {}
        for name, val in zip(names, values):
            # simple casts
            if name == 'quantity':   val = int(val)
            if name in ('price','amount'): val = float(val)
            params[name] = val

        # 6) delegate
        try:
            resp = ClientController.process_request(client_id, action, params)
        except Exception as e:
            print('ERROR:', e)
            resp = [0, False]

        print('RESPONSE:', resp)
        return resp