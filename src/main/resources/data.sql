INSERT INTO usuarios (role, nome, email, senha) 
VALUES  ('ADMIN', 'Administrador', 'admin@example.com', '$2a$10$7TD.VDKiQ3QUGrooJ0urU.AXV8gQ10u6bU5WdkkMkxUxYXReoEr2a'),
        ('USER', 'Bartholomew Kuma', 'bartholomew.kuma@pacifista.com', '$2a$12$oT8EDai39Z1UhC0Fhp2bYeWgr3TsGDVOIbKoQ0gha5iWtyY12v3oy'),
        ('USER', 'Donqixote Doflamingo', 'doflamingo@donquixote.com', '$2a$10$7TD.VDKiQ3QUGrooJ0urU.AXV8gQ10u6bU5WdkkMkxUxYXReoEr2a');

INSERT INTO cabanas (nome, descricao, imagem_url, capacidade, area, preco, cidade, estado, nivel_acesso, proprietario_id)
VALUES  ('Cabana Luminosa', 'Cabana sem barreiras entre arquitetura e natureza com vista privilegiada, cercada por montanhas, florestas e oliveiras.', 'images/solo-luminosa-contra-arquitetura_3.jpg', 10, 500.0, 600.0, 'Luminosa', 'MG', 'DIFICIL', 1),
        ('Chalé do Lago CL', 'Chalé do Lago em Cerro Largo, aconchegante e com vista privilegiada para dias de descanso junto à natureza.', 'images/chale-do-lago-cl.jpg', 2, 120.0, 200.0, 'Cerro Largo', 'RS', 'FACIL', 2),
        ('Chalé La Cabana', 'Chalé em estilo A-FRAME localizado em área rural, ambiente rústico e acolhedor.', 'images/la-cabana.avif', 5, 50.0, 250.0, 'Santo Cristo', 'RS', 'FACIL', 1),
        ('Cabana Aconchego', 'Cabana espaçosa e pet friendly, equipada com piscina, hidromassagem, sinuca premium e área externa com lounge e churrasqueira.', 'images/cabana-aconchego.jpg', 6, 70.0, 450.0, 'Porto Xavier', 'RS', 'FACIL', 1),
        ('Chale Horizonte do Vale', 'Refúgio encantador em meio à natureza, perfeito para relaxar e viver momentos inesquecíveis.', 'images/chale-horizonte-do-vale.jpg', 4, 60.0, 350.0, 'Porto Lucena', 'RS', 'FACIL', 2),
        ('Chale Recanto do Minas', 'Chalé charmoso e aconchegante, cercado pela natureza, ideal para casais em busca de momentos especiais.', 'images/chale-horizonte-do-vale.jpg', 4, 55.0, 350.0, 'Tuparendi', 'RS', 'MEDIO', 1),
        ('Cabana Sítio Caye', 'Refúgio tranquilo cercado pela natureza, com lago, trilhas e opções de lazer para toda a família.', 'images/cabana-sitio-caye.jpg', 6, 80.0, 400.0, 'Roque Gonzales', 'RS', 'MEDIO', 2),
        ('Cabana do Mel', 'Refúgio tranquilo cercado pela natureza, com lago, trilhas e opções de lazer para toda a família.', 'images/cabana-sitio-caye.jpg', 4, 50.0, 250.0, 'Entre-Ijuís', 'RS', 'FACIL', 1);

INSERT INTO reservas (status, usuario_id, cabana_id, preco_total, data_check_in, data_check_out)
VALUES  ('CONFIRMADA', 1, 1, 1800.0, '2025-09-11', '2024-09-14'),
        ('CONFIRMADA', 2, 3, 750.0, '2025-10-05', '2025-10-07'),
        ('CONFIRMADA', 1, 6, 700.0, '2025-12-20', '2025-12-22'),
        ('CANCELADA', 1, 1, 480.0, '2025-09-02', '2024-09-03'),
        ('CANCELADA', 3, 4, 900.0, '2025-11-01', '2025-11-03');