from faker import Faker
import random
from datetime import datetime, date, timedelta

fake = Faker("pt_PT")
random.seed(0)
Faker.seed(0)

sql_lines = []
add = sql_lines.append

# Helper to convert Python values to SQL literals (Postgres-friendly)
def sql_value(v):
    if v is None:
        return "NULL"
    if isinstance(v, str):
        return "'" + v.replace("'", "''") + "'"
    if isinstance(v, (datetime, date)):
        return f"'{v.isoformat()}'"
    return str(v)

q = sql_value

# PARAMETERS
N_UTILIZADORES = 300
N_UTENTES_TOTAL = 180  # including overlap with staff
N_STAFF_TOTAL = 120
N_FORNECEDORES = 20
N_MEDICAMENTOS = 50
N_INVENTARIO = 100
N_MARCACOES = 200
N_RELATORIOS = 100
N_PRESCRICOES = 150
N_INTERNAMENTOS = 50
N_INVENTARIO_ACESSOS = 100

# Role assignment
def prepare_roles(utilizadores):
    overlap = random.sample(utilizadores, 10)
    remaining = [u for u in utilizadores if u not in overlap]
    utentes_only = random.sample(remaining, N_UTENTES_TOTAL - len(overlap))
    remaining = [u for u in remaining if u not in utentes_only]
    staff_only = random.sample(remaining, N_STAFF_TOTAL - len(overlap))
    utentes = utentes_only + overlap
    staff = staff_only + overlap
    return sorted(utentes), sorted(staff), sorted(overlap)

# Insert utilizador
def insert_utilizadores(n=N_UTILIZADORES):
    for i in range(1, n + 1):
        nome = fake.name()
        idade = random.randint(0, 90)
        morada = fake.address().replace("\n", ", ")
        sexo = random.choice(['M', 'F'])
        numero = fake.unique.uuid4()[:10]
        email = fake.unique.email()
        telefone = fake.phone_number()
        password = fake.password(length=10)
        add(
            f"INSERT INTO utilizador (id, nome, idade, morada, sexo, numero_utente_saude, email, telefone, password) "
            f"VALUES ({i}, {q(nome)}, {idade}, {q(morada)}, {q(sexo)}, {q(numero)}, {q(email)}, {q(telefone)}, {q(password)});"
        )

# Utente
def insert_utentes(utentes):
    alergias_lista = [
        "Pólen", "Ácaros", "Penicilina", "Lactose", "Glúten", "Frutos secos",
        "Pelo de gato", "Picadas de insetos", "Marisco", "Poeira", "Niquel", "Antibióticos"
    ]

    doencas_lista = [
        "Diabetes", "Hipertensão", "Asma", "Artrite", "Colesterol alto", "Depressão",
        "Doença cardíaca", "Doença renal crónica", "Epilepsia", "Osteoporose",
        "Doença pulmonar obstrutiva crónica", "Anemia", "Enxaqueca crónica"
    ]

    diagnosticos_lista = [
        "Gripe sazonal", "Infecção urinária", "Enxaqueca", "Dor lombar", "Sinusite",
        "Amigdalite", "Bronquite", "Otite média", "Gastrite", "Dermatite alérgica",
        "Tendinite", "Conjuntivite", "Lombalgia", "Rinite alérgica"
    ]

    vacinas_lista = [
        "COVID-19", "Gripe", "Tétano", "Hepatite B", "HPV", "Sarampo",
        "Rubéola", "Varicela", "Pneumocócica", "Meningocócica", "Hepatite A", "Febre amarela"
    ]
    for uid in utentes:
        alergias = "; ".join(random.sample(alergias_lista, random.randint(1, 2))) if random.random() < 0.15 else None
        doencas = "; ".join(random.sample(doencas_lista, random.randint(1, 2))) if random.random() < 0.2 else None
        diagnosticos = "; ".join(random.sample(diagnosticos_lista, random.randint(1, 2))) if random.random() < 0.25 else None
        vacinas = "; ".join(random.sample(vacinas_lista, random.randint(1, 3))) if random.random() < 0.8 else None

        add(
            f"INSERT INTO utente (utilizador_id, alergias, doencas, diagnosticos, vacinas) "
            f"VALUES ({uid}, {q(alergias)}, {q(doencas)}, {q(diagnosticos)}, {q(vacinas)});"
        )

# Staff
def insert_staff(staff_ids):
    for uid in staff_ids:
        funcao = random.choice(["Médico", "Enfermeiro", "Técnico", "Assistente"])
        especializacao = random.choice(["Cardiologia", "Ortopedia", "Neurologia", "Clínica Geral"])
        salario = round(random.uniform(900, 3500), 2)
        horario = random.choice(["08h-16h", "16h-00h", "00h-08h"])
        add(
            f"INSERT INTO staff (utilizador_id, funcao, especializacao, salario, horario) "
            f"VALUES ({uid}, {q(funcao)}, {q(especializacao)}, {salario}, {q(horario)});"
        )

# Fornecedores
def insert_fornecedores(n=N_FORNECEDORES):
    for i in range(1, n + 1):
        add(
            f"INSERT INTO fornecedor (id, nome, morada, contacto) VALUES "
            f"({i}, {q(fake.company())}, {q(fake.address().replace(chr(10), ', '))}, {q(fake.phone_number())});"
        )

# Medicamentos
def insert_medicamentos():
    medicamentos = [
        ("Paracetamol", "Generis", "Analgésico", "Reduz febre e alivia dores leves", "2026-07-01"),
        ("Ibuprofeno", "Bayer", "Anti-inflamatório", "Usado contra inflamações e dores musculares", "2027-03-15"),
        ("Amoxicilina", "Pfizer", "Antibiótico", "Trata infeções bacterianas", "2026-11-20"),
        ("Omeprazol", "Teva", "Antiácido", "Reduz a produção de ácido no estômago", "2027-09-10"),
        ("Loratadina", "Cinfa", "Antialérgico", "Trata sintomas de alergias", "2026-02-14"),
        ("Atorvastatina", "Sandoz", "Cardiovascular", "Controla níveis de colesterol", "2027-01-25"),
        ("Metformina", "Generis", "Antidiabético", "Ajuda a controlar os níveis de glicose", "2026-10-05"),
        ("Diazepam", "Roche", "Ansiolítico", "Reduz ansiedade e tensão muscular", "2025-12-30"),
        ("Losartan", "Teva", "Antihipertensor", "Controla pressão arterial elevada", "2027-04-09"),
        ("Clopidogrel", "Sanofi", "Anticoagulante", "Previne coágulos sanguíneos", "2026-06-18"),
        ("Cetirizina", "Cinfa", "Antialérgico", "Alivia sintomas de rinite e urticária", "2026-08-10"),
        ("Naproxeno", "Bayer", "Anti-inflamatório", "Reduz inflamação e alivia dor", "2027-02-12"),
        ("Azitromicina", "Pfizer", "Antibiótico", "Trata infeções respiratórias e de pele", "2026-09-30"),
        ("Pantoprazol", "Teva", "Antiácido", "Alivia azia e refluxo gastroesofágico", "2027-06-01"),
        ("Cetoprofeno", "Generis", "Analgésico", "Trata dores musculares e articulares", "2026-03-20"),
        ("Simvastatina", "Sandoz", "Cardiovascular", "Controla o colesterol LDL", "2027-05-19"),
        ("Gliclazida", "Teva", "Antidiabético", "Estimula a libertação de insulina", "2026-04-25"),
        ("Clonazepam", "Roche", "Ansiolítico", "Ajuda em casos de ansiedade e epilepsia", "2025-11-11"),
        ("Enalapril", "Bayer", "Antihipertensor", "Controla pressão arterial e insuficiência cardíaca", "2026-12-05"),
        ("Varfarina", "Sanofi", "Anticoagulante", "Previne tromboses e embolias", "2026-08-22"),
        ("Furosemida", "Generis", "Diurético", "Ajuda na eliminação de líquidos", "2026-07-30"),
        ("Levotiroxina", "Pfizer", "Hormonal", "Substitui hormonas da tiroide", "2027-01-02"),
        ("Ciprofloxacina", "Teva", "Antibiótico", "Trata infeções urinárias e respiratórias", "2026-05-15"),
        ("Diclofenac", "Bayer", "Anti-inflamatório", "Alivia dores articulares e inflamações", "2027-03-12"),
        ("Sertralina", "Pfizer", "Antidepressivo", "Trata depressão e ansiedade", "2026-09-19"),
        ("Escitalopram", "Generis", "Antidepressivo", "Usado para depressão e ataques de pânico", "2026-11-30"),
        ("Prednisolona", "Teva", "Corticosteróide", "Reduz inflamações e alergias severas", "2027-02-18"),
        ("Insulina Glargina", "Sanofi", "Antidiabético", "Controla níveis de glicose no sangue", "2026-06-07"),
        ("Ramipril", "Sandoz", "Cardiovascular", "Controla a pressão e protege o coração", "2027-08-14"),
        ("Propranolol", "Teva", "Cardiovascular", "Controla batimentos cardíacos e pressão", "2026-05-21"),
        ("Salbutamol", "GSK", "Broncodilatador", "Facilita a respiração em asmáticos", "2027-01-29"),
        ("Budesonida", "AstraZeneca", "Corticosteróide", "Trata inflamações nas vias respiratórias", "2026-12-09"),
        ("Montelucaste", "Teva", "Antialérgico", "Previne crises de asma e alergias", "2027-07-17"),
        ("Doxiciclina", "Pfizer", "Antibiótico", "Trata infeções bacterianas da pele e respiratórias", "2026-03-27"),
        ("Citalopram", "Sandoz", "Antidepressivo", "Trata depressão e ansiedade", "2027-02-11"),
        ("Amlodipina", "Teva", "Antihipertensor", "Reduz pressão arterial elevada", "2027-04-06"),
        ("Meloxicam", "Bayer", "Anti-inflamatório", "Trata artrite e dores crónicas", "2026-09-23"),
        ("Ranitidina", "Generis", "Antiácido", "Reduz a produção de ácido gástrico", "2025-12-11"),
        ("Fluoxetina", "Roche", "Antidepressivo", "Melhora o humor e reduz ansiedade", "2026-10-12"),
        ("Tramadol", "Pfizer", "Analgésico", "Trata dores moderadas a severas", "2027-03-03"),
        ("Cetoconazol", "Cinfa", "Antifúngico", "Trata infeções por fungos", "2026-11-25"),
        ("Amoxicilina + Ácido Clavulânico", "Teva", "Antibiótico", "Trata infeções resistentes", "2027-05-05"),
        ("Tamsulosina", "Sandoz", "Urológico", "Trata problemas urinários da próstata", "2026-08-19"),
        ("Rosuvastatina", "Pfizer", "Cardiovascular", "Reduz colesterol e triglicéridos", "2027-06-20"),
        ("Bisoprolol", "Teva", "Cardiovascular", "Reduz a carga de trabalho do coração", "2027-02-08"),
        ("Hidroclorotiazida", "Sandoz", "Diurético", "Ajuda na retenção de líquidos", "2026-04-10"),
        ("Mirtazapina", "Generis", "Antidepressivo", "Ajuda no sono e na ansiedade", "2027-09-01"),
        ("Gabapentina", "Pfizer", "Anticonvulsivante", "Trata dores neuropáticas e epilepsia", "2026-12-22"),
        ("Topiramato", "Teva", "Anticonvulsivante", "Usado em epilepsia e enxaqueca", "2027-10-18"),
        ("Haloperidol", "Janssen", "Antipsicótico", "Trata distúrbios psicóticos e agitação", "2026-11-11")
    ]

    for i, (nome, marca, tipo, descricao, validade) in enumerate(medicamentos, start=1):
        add(
            f"INSERT INTO medicamento (id, nome, marca, tipo_de_medicamento, descricao, validade) "
            f"VALUES ({i}, {q(nome)}, {q(marca)}, {q(tipo)}, {q(descricao)}, {q(validade)});"
        )

# Inventario
def insert_inventario(n=N_INVENTARIO):
    inventario_qty = {}
    equipamentos = [
        "Estetoscópio", "Termómetro digital", "Tensiómetro", "Seringa 5ml", "Luvas descartáveis",
        "Máscara cirúrgica", "Cadeira de rodas", "Monitor cardíaco", "Oxímetro", "Desfibrilhador",
        "Bisturi", "Pinça", "Compressas estéreis", "Gel desinfetante", "Computador clínico",
        "Aparelho de ECG", "Mesa cirúrgica", "Lâmpada de exame", "Balança médica", "Avental descartável",
        "Maca hospitalar", "Suporte de soro", "Tabuleiro cirúrgico", "Bengala ajustável", "Cama articulada",
        "Tubo de oxigénio", "Nebulizador", "Foco cirúrgico", "Aspirador cirúrgico", "Eletrocardiógrafo",
        "Monitor de sinais vitais", "Bomba de infusão", "Desinfetante de superfície", "Tapete antiestático",
        "Contentor de resíduos biológicos", "Kit de sutura", "Gaze esterilizada", "Tesoura médica", "Estufa de esterilização", "Bisturi elétrico",
        "Fita adesiva médica", "Suporte de instrumentos", "Carro de emergência", "Cofre de medicamentos", "Avental de chumbo",
        "Protetor facial", "Câmara de isolamento", "Detector de batimentos fetais", "Kit de primeiros socorros", "Caixa térmica de transporte"
    ]

    for i in range(1, n + 1):
        quantidade = random.randint(10, 300)
        data_entrega = fake.date_between(start_date="-60d", end_date="today")
        fornecedor_id = random.randint(1, N_FORNECEDORES)

        if i <= 20:
            # medication stock
            medicamento_id = random.randint(1, N_MEDICAMENTOS)
            nome = f"Lote de {fake.word().capitalize()}"
        else:
            # equipment
            medicamento_id = "NULL"
            nome = random.choice(equipamentos)

        inventario_qty[i] = quantidade
        add(
            f"INSERT INTO inventario (id, nome, quantidade, data_entrega, fornecedor_id, medicamento_id) "
            f"VALUES ({i}, {q(nome)}, {quantidade}, {q(data_entrega)}, {fornecedor_id}, {medicamento_id});"
        )
    return inventario_qty


# Marcacoes
def insert_marcacoes(n=N_MARCACOES, utentes_pool=None, staff_pool=None):
    marcacao_ids = []
    used_staff_datetime = set()
    used_utente_datetime = set()
    for i in range(1, n + 1):
        data = fake.date_between(start_date="-30d", end_date="+30d")
        hour = random.randint(8, 17)
        minute = random.choice([0, 15, 30, 45])
        hora = f"{hour:02d}:{minute:02d}:00"
        tipo = random.choice(["Consulta", "Exame", "Cirurgia"])
        estado = random.choices(["Agendada", "Cancelada"], weights=[85,15])[0]
        utente_id = random.choice(utentes_pool)
        staff_id = random.choice(staff_pool)
        attempts = 0
        while ((staff_id, str(data), hora) in used_staff_datetime or
               (utente_id, str(data), hora) in used_utente_datetime) and attempts < 20:
            data = fake.date_between(start_date="-30d", end_date="+30d")
            hour = random.randint(8, 17)
            minute = random.choice([0, 15, 30, 45])
            hora = f"{hour:02d}:{minute:02d}:00"
            attempts += 1
        used_staff_datetime.add((staff_id, str(data), hora))
        used_utente_datetime.add((utente_id, str(data), hora))
        add(
            f"INSERT INTO marcacao (id, data, hora, tipo_consulta_exame, estado, utente_id, staff_id) "
            f"VALUES ({i}, {q(data)}, {q(hora)}, {q(tipo)}, {q(estado)}, {utente_id}, {staff_id});"
        )
        marcacao_ids.append((i, estado))
    agendadas = [mid for (mid, est) in marcacao_ids if est == 'Agendada']
    return [mid for (mid, _) in marcacao_ids], agendadas

# Relatorios
def insert_relatorios(n=N_RELATORIOS, utentes_pool=None, agendadas=None):
    if not agendadas:
        raise RuntimeError("No 'Agendada' marcacoes available for relatorios")

    alergias_lista = [
        "Pólen", "Ácaros", "Penicilina", "Lactose", "Glúten", "Frutos secos",
        "Pelo de gato", "Picadas de insetos", "Marisco", "Poeira", "Niquel", "Antibióticos"
    ]

    doencas_lista = [
        "Diabetes", "Hipertensão", "Asma", "Artrite", "Colesterol alto", "Depressão",
        "Doença cardíaca", "Doença renal crónica", "Epilepsia", "Osteoporose",
        "Doença pulmonar obstrutiva crónica", "Anemia", "Enxaqueca crónica"
    ]

    vacinas_lista = [
        "COVID-19", "Gripe", "Tétano", "Hepatite B", "HPV", "Sarampo",
        "Rubéola", "Varicela", "Pneumocócica", "Meningocócica", "Hepatite A", "Febre amarela"
    ]

    relatorio_ids = []

    for i in range(1, n + 1):
        data = fake.date_this_year()
        hour = random.randint(8, 17)
        minute = random.choice([0, 15, 30, 45])
        hora = f"{hour:02d}:{minute:02d}:00"

        desc_prob = fake.sentence(nb_words=8)
        desc_trat = fake.sentence(nb_words=8)

        # 10% probability for each field
        novas_alergias = (
            "; ".join(random.sample(alergias_lista, k=random.randint(1, 2)))
            if random.random() < 0.1 else None
        )

        novas_doencas = (
            "; ".join(random.sample(doencas_lista, k=random.randint(1, 2)))
            if random.random() < 0.1 else None
        )

        novas_vacinas = (
            "; ".join(random.sample(vacinas_lista, k=1))
            if random.random() < 0.1 else None
        )

        utente_id = random.choice(utentes_pool)
        marcacao_id = random.choice(agendadas)
        agendadas.remove(marcacao_id)

        add(
            f"INSERT INTO relatorio_medico (id, data, hora, descricao_problema, descricao_tratamento, "
            f"novas_alergias, novas_doencas, novas_vacinas, utente_id, marcacao_id) "
            f"VALUES ({i}, {q(data)}, {q(hora)}, {q(desc_prob)}, {q(desc_trat)}, "
            f"{q(novas_alergias)}, {q(novas_doencas)}, {q(novas_vacinas)}, {utente_id}, {marcacao_id});"
        )
        relatorio_ids.append(i)

    return relatorio_ids

# Relatorio_Staff
def insert_staff(staff_ids):
    especializacoes = ["Cardiologia", "Ortopedia", "Neurologia", "Clínica Geral", "Pediatria", "Oncologia", "Dermatologia"]
    for uid in staff_ids:
        funcao = random.choice(["Médico", "Enfermeiro", "Técnico", "Assistente"])
        salario = round(random.uniform(900, 3500), 2)
        horario = random.choice(["08h-16h", "16h-00h", "00h-08h"])

        # Doctors: 90% chance to have a specialization
        # Nurses: 25% chance
        # Others: 10% chance
        if funcao == "Médico" and random.random() < 0.9:
            especializacao = random.choice(especializacoes)
        elif funcao == "Enfermeiro" and random.random() < 0.25:
            especializacao = random.choice(["Cuidados Intensivos", "Pediatria", "Urgência"])
        elif funcao == "Técnico" and random.random() < 0.1:
            especializacao = random.choice(["Radiologia", "Laboratório"])
        else:
            especializacao = None

        add(
            f"INSERT INTO staff (utilizador_id, funcao, especializacao, salario, horario) "
            f"VALUES ({uid}, {q(funcao)}, {q(especializacao)}, {salario}, {q(horario)});"
        )


# Add extra staff safely
def add_extra_staff_to_reports(relatorio_ids, staff_pool, existing_pairs, max_extra=2, probability=0.25):
    for rel_id in relatorio_ids:
        if random.random() < probability:
            extra_count = random.randint(1, max_extra)
            available_staff = [s for s in staff_pool if (rel_id, s) not in existing_pairs]
            if not available_staff:
                continue
            chosen = random.sample(available_staff, min(extra_count, len(available_staff)))
            for s in chosen:
                add(f"INSERT INTO relatorio_staff (relatorio_id, staff_id) VALUES ({rel_id}, {s});")
                existing_pairs.add((rel_id, s))

def insert_relatorio_staff(relatorio_ids, staff_pool):
    pairs = set()
    for rel_id in relatorio_ids:
        staff_id = random.choice(staff_pool)
        add(f"INSERT INTO relatorio_staff (relatorio_id, staff_id) VALUES ({rel_id}, {staff_id});")
        pairs.add((rel_id, staff_id))
    return pairs

# Prescricoes
def insert_prescricoes(n=N_PRESCRICOES, utentes_pool=None, relatorio_ids=None):
    for i in range(1, n + 1):
        utente_id = random.choice(utentes_pool)
        medicamento_id = random.randint(1, N_MEDICAMENTOS)
        relatorio_id = random.choice(relatorio_ids)
        data = fake.date_this_year()
        quantidade = random.randint(1, 5)
        instr = fake.sentence(nb_words=6)
        add(
            f"INSERT INTO prescricao (id, utente_id, medicamento_id, relatorio_medico_id, data, quantidade, instrucoes) "
            f"VALUES ({i}, {utente_id}, {medicamento_id}, {relatorio_id}, {q(data)}, {quantidade}, {q(instr)});"
        )

# Internamentos
def insert_internamentos(n=N_INTERNAMENTOS, utentes_pool=None, staff_pool=None):
    last_end_by_utente = {}
    created = 0
    i = 1
    while created < n:
        data_inicio = fake.date_between(start_date="-200d", end_date="-10d")
        dur = random.randint(3, 20)
        data_fim = data_inicio + timedelta(days=dur)
        utente_id = random.choice(utentes_pool)
        staff_id = random.choice(staff_pool)
        prev_end = last_end_by_utente.get(utente_id)
        if prev_end and data_inicio <= prev_end:
            data_inicio = prev_end + timedelta(days=1)
            data_fim = data_inicio + timedelta(days=dur)
        last_end_by_utente[utente_id] = data_fim
        add(
            f"INSERT INTO internamento (id, quarto, data_inicio, data_fim, utente_id, staff_id) "
            f"VALUES ({i}, {q('Q' + str(random.randint(1, 200)))}, {q(data_inicio)}, {q(data_fim)}, {utente_id}, {staff_id});"
        )
        created += 1
        i += 1

# Inventario_acessos
def insert_inventario_acessos(n=N_INVENTARIO_ACESSOS, staff_ids=None, inventario_qty=None):
    used_pairs = set()
    i = 1
    attempts = 0
    while i <= n and attempts < n * 10:
        staff_id = random.choice(staff_ids)
        inventario_id = random.randint(1, N_INVENTARIO)
        if (staff_id, inventario_id) in used_pairs:
            attempts += 1
            continue
        current_qty = inventario_qty.get(inventario_id, 0)
        if current_qty <= 0:
            attempts += 1
            continue
        qtd_tirada = random.randint(1, min(5, current_qty))
        inventario_qty[inventario_id] = current_qty - qtd_tirada
        data_acesso = fake.date_this_year()
        add(
            f"INSERT INTO inventario_acessos (id, staff_id, inventario_id, quantidade_tirada, data_acesso) "
            f"VALUES ({i}, {staff_id}, {inventario_id}, {qtd_tirada}, {q(data_acesso)});"
        )
        used_pairs.add((staff_id, inventario_id))
        i += 1

# Generate all inserts
print("Generating trigger-safe fake SQL inserts...")

utilizadores = list(range(1, N_UTILIZADORES + 1))
insert_utilizadores(N_UTILIZADORES)

utentes, staff, overlap = prepare_roles(utilizadores)
insert_utentes(utentes)
insert_staff(staff)

insert_fornecedores(N_FORNECEDORES)
insert_medicamentos()
inventario_qty = insert_inventario(N_INVENTARIO)

marcacao_ids, agendadas = insert_marcacoes(N_MARCACOES, utentes, staff)
relatorio_ids = insert_relatorios(N_RELATORIOS, utentes, agendadas.copy())

# Relatorio staff
existing_pairs = insert_relatorio_staff(relatorio_ids, staff)
add_extra_staff_to_reports(relatorio_ids, staff, existing_pairs)

insert_prescricoes(N_PRESCRICOES, utentes, relatorio_ids)
insert_internamentos(N_INTERNAMENTOS, utentes, staff)
insert_inventario_acessos(N_INVENTARIO_ACESSOS, staff, inventario_qty)

# Write to file
with open("data.sql", "w", encoding="utf-8") as f:
    f.write("-- Trigger-safe fake data generated by Faker\n\n")
    f.write("\n".join(sql_lines))

print(f"✅ data.sql generated successfully with {len(sql_lines)} INSERT statements (trigger-safe).")
