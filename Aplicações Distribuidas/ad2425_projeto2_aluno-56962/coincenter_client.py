"""
Aplicações Distribuídas - Projeto 1 - coincenter_client.py
Números de aluno: 56962
"""

import sys
from net_client import *
from coincenter_stub import *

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
    conn_sock = Stub(id_participant,HOST, PORT)
    conn_sock.connect()
    print( ' -------------- WELCOME ---------------')

    ### código ###
        # connect to server
    while True:
        try:
            if id_participant == str(0):
                show_manager_menu()
            else:
                show_user_menu()

            command = input('command > ')
            commandSplit = [arg for arg in command.split(';') if arg.strip()]
            commandToSend = command + ";" + str(id_participant)

            if commandSplit[0] == 'ADD_ASSET':
                if len(commandSplit) != 5:
                    print('ERROR')
                else:
                    print('\nCOMMAND RECEIVED: ',commandToSend,)
                    print('\nRECV: ',conn_sock.add_asset(commandSplit, id_participant))
                    print('\n')
            
            if commandSplit[0] == 'GET_ALL_ASSETS':
                if len(commandSplit) != 1:
                    print('ERROR')
                else:
                    print('\nCOMMAND RECEIVED: ',commandToSend,)
                    print( '\nRECV: ',conn_sock.get_all_assets(commandSplit, id_participant))
                    print('\n')
                    
            if commandSplit[0] == 'REMOVE_ASSET':
                if len(commandSplit) != 2:
                    print('ERROR')
                else:
                    print('\nCOMMAND RECEIVED: ',commandToSend,)
                    print('\nRECV: ', conn_sock.remove_asset(commandSplit, id_participant))
                    print('\n')
            if commandSplit[0] == 'EXIT':
                if len(commandSplit) != 1:
                    print('ERROR')
                else:
                    print('\nCOMMAND RECEIVED: ',commandToSend,)
                    print('\nRECV: ', conn_sock.exit(commandSplit, id_participant))
                    print('\n')
                    break
            if commandSplit[0] == 'GET_ASSETS_BALANCE':
                if len(commandSplit) != 1:
                    print('ERROR')
                else:
                    print('\nCOMMAND RECEIVED: ',commandToSend,)
                    print('\nRECV: ', conn_sock.get_assets_balance(commandSplit, id_participant))
                    print('\n')

            elif commandSplit[0] == 'DEPOSIT':
                if len(commandSplit) != 2:
                    print('ERROR')
                else:
                    print('\nCOMMAND RECEIVED: ',commandToSend,)
                    print('\nRECV: ', conn_sock.deposit(commandSplit, id_participant))
                    print('\n')
                    
            elif commandSplit[0] == 'WITHDRAW':
                if len(commandSplit) != 2:
                    print('ERROR')
                else:
                    print('\nCOMMAND RECEIVED: ',commandToSend,)
                    print('\nRECV: ', conn_sock.withdraw(commandSplit, id_participant))
                    print('\n')
                    
            elif commandSplit[0] == 'BUY':
                if len(commandSplit) != 3:
                    print('ERROR')
                else:
                    print('\nCOMMAND RECEIVED: ',commandToSend,)
                    print('\nRECV: ', conn_sock.buy(commandSplit, id_participant))
                    print('\n')

            elif commandSplit[0] == 'SELL':
                if len(commandSplit) != 3:
                    print('ERROR')
                else:
                    print('\nCOMMAND RECEIVED: ',commandToSend,)
                    print('\nRECV: ', conn_sock.sell(commandSplit, id_participant))
                    print('\n')



        except KeyboardInterrupt:
            break


        except BrokenPipeError:
            print("Server went down")
            break

    conn_sock.close()
           


if __name__ == "__main__":
    main()