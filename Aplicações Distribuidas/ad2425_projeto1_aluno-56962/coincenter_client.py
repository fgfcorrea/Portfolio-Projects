"""
Aplicações Distribuídas - Projeto 1 - coincenter_client.py
Números de aluno: 56962
"""

import sys
from net_client import *

### código do programa principal ###
def show_manager_menu():
    print('###### MANAGER MENU ######')
    print('----GET_ALL_ASSETS')
    print('----ADD_ASSET ; SYMBOL ; NAME ; PRICE ; QUANTITY ')
    print('----REMOVE_ASSET ; SYMBOL')
    print('----EXIT')

def show_user_menu():
    print('###### USER MENU ######')
    print('----GET_ALL_ASSETS')
    print('----GET_ASSETS_BALANCE')
    print('----BUY ; SYMBOL ; QUANTITY')
    print('----SELL ; SYMBOL ; QUANTITY')
    print('----DEPOSIT ; AMOUNT')
    print('----WITHDRAW ; AMOUNT')

def main():
    if len(sys.argv) != 4:
        print("Usage: python3 coincenter_client.py user_id server_ip server_port")
        sys.exit(1)

    id_participant = str(sys.argv[1])
    HOST = sys.argv[2]
    PORT = int(sys.argv[3])
    conn_sock = NetClient(id_participant,HOST, PORT)

    ### código ###
    try:
        # connect to server
        conn_sock.connect()
        print( ' -------------- WELCOME ---------------')
        while True:
            if id_participant == str(0):
                show_manager_menu()
            else:
                show_user_menu()

            command = input('command > ')
            commandSplit = [arg for arg in command.split(';') if arg.strip()]
            commandToSend = command + ";" + str(id_participant)

            # EXIT COMMAND
            if command == 'EXIT':
                break
            if commandSplit[0] == 'GET_ALL_ASSETS' and len(commandSplit) != 1:
                print('ERROR')

            elif commandSplit[0] == 'GET_ASSETS_BALANCE' and len(commandSplit) != 1:
                print('ERROR')
            
            elif commandSplit[0] == 'REMOVE_ASSET' and len(commandSplit) != 2:
                print('ERROR')

            elif commandSplit[0] == 'ADD_ASSET' and len(commandSplit) != 5:
                print('ERROR')
            
            elif commandSplit[0] == 'BUY' and len(commandSplit) != 3:
                print('ERROR')

            elif commandSplit[0] == 'SELL'  and len(commandSplit) != 3:
                print('ERROR')
            
            elif commandSplit[0] == 'DEPOSIT' and  len(commandSplit) != 2:
                print('ERROR')
            
            elif commandSplit[0] == 'WITHDRAW' and len(commandSplit) != 2:
                print('ERROR')

            else:
                commandSplit.append(id_participant)
                message = commandToSend
                conn_sock.send(message)
                resp = conn_sock.recv()
                print('SENT: ', commandToSend, '\nRECV: ', resp)
           
    finally:
        # Ensure the socket is closed when exiting
        conn_sock.close()
        print("Connection closed.")

if __name__ == "__main__":
    main()