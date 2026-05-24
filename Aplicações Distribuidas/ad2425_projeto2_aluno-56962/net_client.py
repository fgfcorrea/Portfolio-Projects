"""
Aplicações Distribuídas - Projeto 1 - net_client.py
Número de aluno: 56962
"""
import sock_utils
import pickle
import struct

class NetClient:
    def __init__(self, id, host, port):
        self.id = id
        self.host = host
        self.port = port

    def connect(self):
        self.conn_sock = sock_utils.create_tcp_client_socket(self.host, self.port)
        return self.conn_sock
        
     
    def send(self, data):      
        data_bytes = pickle.dumps(data)
        data_size_bytes = struct.pack('i',len(data_bytes))
        self.conn_sock.sendall(data_size_bytes)
        self.conn_sock.sendall(data_bytes)

    def recv(self):
        # receção de tamanho e resposta
        size_bytes = sock_utils.receive_all(self.conn_sock, 4)
        size = struct.unpack('i',size_bytes)[0]
        resp_bytes = sock_utils.receive_all(self.conn_sock, size)
        resp = pickle.loads(resp_bytes)

        return resp

    def close(self):
        self.conn_sock.close()