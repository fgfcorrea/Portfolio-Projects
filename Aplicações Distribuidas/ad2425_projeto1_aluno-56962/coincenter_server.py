"""
Aplicações Distribuídas - Projeto 1 - coincenter_server.py

Números de aluno: 56962
"""

import sys
import signal
from net_server import *
import coincenter_data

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
    Center_data = coincenter_data
    ### código ###
    # recebe msg
    while True:

    # aceita conexao do cliente
        client_socket, client_address = server.accept()
        print('connected to client ' + str(client_address))
        
        try:
            while True:
                # recebe msg
                msgFromClient = server.recv(client_socket)
                if not msgFromClient:  # Check for client disconnect
                    print(f"Client disconnected.")
                    break    
                resp = ''

                resp = Center_data.ClientController().process_request(msgFromClient)
                server.send(client_socket,str(resp))
                print('COMMAND: ', msgFromClient)
                print('RESPONSE:', resp)    
        finally:
            client_socket.close()
                


if __name__ == "__main__":
    main()
