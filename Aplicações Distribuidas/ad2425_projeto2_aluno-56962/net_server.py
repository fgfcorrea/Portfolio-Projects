"""
Aplicações Distribuídas - Projeto 1 - net_server.py
Número de aluno: 56962
"""
import sock_utils
import struct 
import pickle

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
        
       # receive from client 
        size_bytes = sock_utils.receive_all(client_socket, 4) 
        if size_bytes == None:
            return None
        size = struct.unpack('i', size_bytes)[0]

        msg_bytes = sock_utils.receive_all(client_socket, size)  
        msg = pickle.loads(msg_bytes)

        return msg 

    
    def send(self,client_socket, data):
        # send to client
        data_bytes = pickle.dumps(data)  # Convert data to bytes
        data_size_bytes = struct.pack('i', len(data_bytes))

        client_socket.sendall(data_size_bytes)  # Use client_socket
        client_socket.sendall(data_bytes)      # Use client_socket


    def close(self):
        self.sock.close()