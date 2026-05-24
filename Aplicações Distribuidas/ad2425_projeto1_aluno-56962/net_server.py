"""
Aplicações Distribuídas - Projeto 1 - net_server.py
Número de aluno: 56962
"""
import sock_utils

class NetServer:
    def __init__(self, host, port):
        self.host = str(host)
        self.port = int(port)
        self.sock = sock_utils.create_tcp_server_socket(self.host, self.port)
        self.sock.listen()
    
    def accept(self):
        client_socket, client_address = self.sock.accept()
        return  client_socket, client_address
        
    def recv(self,client_socket):
        data = client_socket.recv(1024)
        return data.decode()  # Decode the received data

    
    def send(self,client_socket, data):
        client_socket.sendall(data.encode())

    def close(self):
        self.sock.close()