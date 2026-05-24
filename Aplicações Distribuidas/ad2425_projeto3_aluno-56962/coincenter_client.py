"""
Aplicações Distribuídas - Projeto 3 - coincenter_client.py
Números de aluno: 56962
"""

import sys
from coincenter_stub import Stub
from kazoo.client import KazooClient
import threading


### código do programa principal ###
def show_manager_menu():
    print('###### MANAGER MENU ######')
    print('----GET_ALL_ASSETS')
    print('----ADD_ASSET ; SYMBOL ; NAME ; PRICE ; QUANTITY')
    print('----REMOVE_ASSET ; SYMBOL')
    print('----TRANSACTIONS;DATE START XX-XX-XXXX; DATE END XX-XX-XXXX')
    print('----EXIT')


def show_user_menu():
    print('###### USER MENU ######')
    print('----GET_ALL_ASSETS')
    print('----GET_ASSETS_BALANCE')
    print('----BUY ; SYMBOL ; QUANTITY')
    print('----SELL ; SYMBOL ; QUANTITY')
    print('----DEPOSIT ; AMOUNT')
    print('----WITHDRAW ; AMOUNT')
    print('----EXIT')

def watch_new_assets():
    zk = KazooClient(hosts='127.0.0.1:2181')
    zk.start()

    def asset_update_watcher(data, stat, event):
        if data:
            print("\n🔔 NEW ASSET ADDED BY MANAGER:", data.decode())
            print("Type a command > ", end="", flush=True)

    zk.DataWatch("/new_assets", asset_update_watcher)
def main():
    if len(sys.argv) != 4:
        print(
            "Usage: python3 coincenter_client.py user_id server_ip server_port"
        )
        sys.exit(1)

    id_participant = sys.argv[1]
    HOST = sys.argv[2]
    PORT = int(sys.argv[3])

    conn_sock = Stub(id_participant, HOST, PORT)
    print('Connection:', conn_sock.connect())
    print('-------------- WELCOME ---------------')

    if id_participant != '0':
        threading.Thread(target=watch_new_assets, daemon=True).start()

    while True:
        try:
            if id_participant == '0':
                show_manager_menu()
            else:
                show_user_menu()

            command = input('command > ').strip()
            if not command:
                continue

            commandSplit = [
                arg.strip() for arg in command.split(';') if arg.strip()
            ]
            cmd = commandSplit[0].upper()

            if cmd == 'ADD_ASSET':
                if len(commandSplit) != 5:
                    print('ERROR: Invalid number of arguments.')
                else:
                    print('RECV:',
                          conn_sock.add_asset(commandSplit, id_participant))

            elif cmd == 'GET_ALL_ASSETS':
                print('RECV:',
                      conn_sock.get_all_assets(commandSplit, id_participant))

            elif cmd == 'REMOVE_ASSET':
                if len(commandSplit) != 2:
                    print('ERROR: Invalid number of arguments.')
                else:
                    print('RECV:',
                          conn_sock.remove_asset(commandSplit, id_participant))
                    
            elif cmd == 'TRANSACTIONS':
                if len(commandSplit) != 3:
                    print('ERROR: Invalid number of arguments.')
                else:
                    print('RECV:',
                          conn_sock.transactions(commandSplit, id_participant))
        

            elif cmd == 'GET_ASSETS_BALANCE':
                print(
                    'RECV:',
                    conn_sock.get_assets_balance(commandSplit, id_participant))

            elif cmd == 'DEPOSIT':
                if len(commandSplit) != 2:
                    print('ERROR: Invalid number of arguments.')
                else:
                    print('RECV:',
                          conn_sock.deposit(commandSplit, id_participant))

            elif cmd == 'WITHDRAW':
                if len(commandSplit) != 2:
                    print('ERROR: Invalid number of arguments.')
                else:
                    print('RECV:',
                          conn_sock.withdraw(commandSplit, id_participant))

            elif cmd == 'BUY':
                if len(commandSplit) != 3:
                    print('ERROR: Invalid number of arguments.')
                else:
                    print('RECV:', conn_sock.buy(commandSplit, id_participant))

            elif cmd == 'SELL':
                if len(commandSplit) != 3:
                    print('ERROR: Invalid number of arguments.')
                else:
                    print('RECV:', conn_sock.sell(commandSplit,
                                                  id_participant))

            elif cmd == 'EXIT':
                print('RECV:', conn_sock.exit(commandSplit, id_participant))
                break

            else:
                print('ERROR: Unknown command.')

        except KeyboardInterrupt:
            print("\nInterrupted by user.")
            break
        except Exception as e:
            print("ERROR:", str(e))
            break

    conn_sock.close()


if __name__ == "__main__":
    main()
