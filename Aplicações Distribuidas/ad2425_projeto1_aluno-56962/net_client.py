"""
Aplicações Distribuídas - Projeto 1 - net_client.py
Número de aluno: 56962
"""
import sock_utils

class NetClient:
    def __init__(self, id, host, port):
        self.id = id
        self.host = host
        self.port = port

    def connect(self):
        self.conn_sock = sock_utils.create_tcp_client_socket(self.host, self.port)
        return self.conn_sock
        
     
    def send(self, data):
         self.conn_sock.sendall(data.encode())

    def recv(self):
        data = self.conn_sock.recv(1024)
        return data.decode()

    def close(self):
        self.conn_sock.close()