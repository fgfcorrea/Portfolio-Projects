"""
Aplicações Distribuídas - Projeto 1 - sock_utils.py
Número de aluno: 56962
"""
import socket as s


def create_tcp_server_socket(address='localhost', port=9999, queue_size=1):
    sock = s.socket(s.AF_INET, s.SOCK_STREAM)
    sock.setsockopt(s.SOL_SOCKET, s.SO_REUSEADDR, 1)
    sock.bind((address, port))
    return sock


def create_tcp_client_socket(address='localhost', port=9999):
    sock = s.socket(s.AF_INET, s.SOCK_STREAM)
    sock.connect((address, port))
    return sock


def receive_all(socket, length):
    data = bytearray()

    while len(data) < length:
        try:
            packet = socket.recv(length - len(data))

            if not packet:  # Client disconnected
                return None  # Return None to signal a disconnect

            data.extend(packet)

        except (ConnectionResetError, EOFError, BrokenPipeError):
            print("Client forcibly disconnected.")
            return None  # Return None to signal a disconnect


    return data
