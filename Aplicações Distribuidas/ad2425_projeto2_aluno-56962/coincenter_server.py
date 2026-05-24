"""
Aplicações Distribuídas - Projeto 1 - coincenter_server.py

Números de aluno: 56962
"""

import sys
import signal
from net_server import *
import coincenter_data
import select as sel
import pickle
from coincenter_skel import *
### código do programa principal ###
server = None


def handle_shutdown(signum, frame):
    global server
    if server:
        server.close()
    sys.exit(0)


signal.signal(signal.SIGINT, handle_shutdown)


def main():
    if len(sys.argv) != 3:
        print("Usage: python3 coincenter_server.py server_ip server_port")
        sys.exit(1)

    global server

    server_ip = sys.argv[1]
    server_port = int(sys.argv[2])

    signal.signal(signal.SIGINT, handle_shutdown)
    print("Listening...")
    server = NetServer(server_ip, server_port)
    Center_data = ListSkeleton()
    socket_list = [sys.stdin, server.sock]
    ### código ###

    while True:
        socket_list = [s for s in socket_list if s.fileno() != -1]

        R, W, X = sel.select(socket_list, [], [])

        # aceita conexao do cliente
        for sckt in R:

            if sckt is sys.stdin:
                input = sys.stdin.readline().strip()
                if input == 'EXIT':
                    print('Server Closed')
                    server.close()
                    sys.exit(0)
            elif sckt is server.sock:
                client_socket, client_address = server.accept()
                print('connected to client ' + str(client_address))
                socket_list.append(client_socket)
            else:

                try:
                      # recebe msg

                    msg = server.recv(sckt)

                    if not msg:  # Client disconnected (empty message)
                        print("Client disconnected.")
                        socket_list.remove(sckt)
                        sckt.close()
                        continue

                    resp = Center_data.processMessage(msg)

                    server.send(sckt, resp)

                    if resp[0] == 41 or resp[
                            0] == 91:  # Check for client disconnect
                        print(f"Client disconnected.")

                        socket_list.remove(sckt)
                        sckt.close()
                        continue

                except (ConnectionResetError, EOFError,BrokenPipeError):
                    print("Client disconnected.")
                    socket_list.remove(sckt)
                    sckt.close()
        

                except Exception as e:
                    print(f"ERROR: {e}")
                    if sckt in socket_list:
                        socket_list.remove(sckt)
                    sckt.close()  # Close socket only if an error occurs
                    


  


if __name__ == "__main__":
    main()
