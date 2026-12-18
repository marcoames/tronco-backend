INSERT INTO usuarios (id, role, nome, email, senha)
VALUES
    (1, 'ADMIN', 'Administrador', 'admin@example.com', '$2a$10$7TD.VDKiQ3QUGrooJ0urU.AXV8gQ10u6bU5WdkkMkxUxYXReoEr2a'),
    (2, 'USER', 'Bartholomew Kuma', 'bartholomew.kuma@pacifista.com', '$2a$12$oT8EDai39Z1UhC0Fhp2bYeWgr3TsGDVOIbKoQ0gha5iWtyY12v3oy'),
    (3, 'USER', 'Donqixote Doflamingo', 'doflamingo@donquixote.com', '$2a$10$7TD.VDKiQ3QUGrooJ0urU.AXV8gQ10u6bU5WdkkMkxUxYXReoEr2a');

INSERT INTO cabanas (id, nome, descricao, imagem_url, capacidade, area, preco, cidade, estado, nivel_acesso, proprietario_id)
VALUES
    (1, 'Cabana Luminosa', 'Cabana sem barreiras entre arquitetura e natureza com vista privilegiada, cercada por montanhas, florestas e oliveiras.', 'images/solo-luminosa-contra-arquitetura_3.jpg', 10, 500.0, 600.0, 'Luminosa', 'MG', 'DIFICIL', 1),
    (2, 'Chalé do Lago CL', 'Chalé do Lago em Cerro Largo, aconchegante e com vista privilegiada para dias de descanso junto à natureza.', 'images/chale-do-lago-cl.jpg', 2, 120.0, 200.0, 'Cerro Largo', 'RS', 'FACIL', 2),
    (3, 'Chalé La Cabana', 'Chalé em estilo A-FRAME localizado em área rural, ambiente rústico e acolhedor.', 'images/la-cabana.avif', 5, 50.0, 250.0, 'Santo Cristo', 'RS', 'FACIL', 1),
    (4, 'Cabana Aconchego', 'Cabana espaçosa e pet friendly, equipada com piscina, hidromassagem, sinuca premium e área externa com lounge e churrasqueira.', 'images/cabana-aconchego.jpg', 6, 70.0, 450.0, 'Porto Xavier', 'RS', 'FACIL', 1),
    (5, 'Chale Horizonte do Vale', 'Refúgio encantador em meio à natureza, perfeito para relaxar e viver momentos inesquecíveis.', 'images/chale-horizonte-do-vale.jpg', 4, 60.0, 350.0, 'Porto Lucena', 'RS', 'FACIL', 2),
    (6, 'Chale Recanto do Minas', 'Chalé charmoso e aconchegante, cercado pela natureza, ideal para casais em busca de momentos especiais.', 'images/recanto-do-minas.webp', 4, 55.0, 350.0, 'Tuparendi', 'RS', 'MEDIO', 1),
    (7, 'Cabana Sítio Caye', 'Refúgio tranquilo cercado pela natureza, com lago, trilhas e opções de lazer para toda a família.', 'images/cabana-sitio-caye.jpg', 6, 80.0, 400.0, 'Roque Gonzales', 'RS', 'MEDIO', 2),
    (8, 'Cabana do Mel', 'Refúgio tranquilo cercado pela natureza, com lago, trilhas e opções de lazer para toda a família.', 'images/cabana-do-mel.jpeg', 4, 50.0, 250.0, 'Entre-Ijuís', 'RS', 'FACIL', 1);

INSERT INTO reservas (id, status, usuario_id, cabana_id, preco_total, data_check_in, data_check_out)
VALUES
    (1, 'CONFIRMADA', 1, 1, 1800.0, '2025-09-11', '2025-09-14'),
    (2, 'CONFIRMADA', 2, 3, 750.0, '2025-10-05', '2025-10-07'),
    (3, 'CONFIRMADA', 1, 6, 700.0, '2025-12-20', '2025-12-22'),
    (4, 'CANCELADA', 1, 1, 480.0, '2025-09-02', '2025-09-03'),
    (5, 'CANCELADA', 3, 4, 900.0, '2025-11-01', '2025-11-03');

ALTER TABLE usuarios ALTER COLUMN id RESTART WITH 4;
ALTER TABLE cabanas ALTER COLUMN id RESTART WITH 9;
ALTER TABLE reservas ALTER COLUMN id RESTART WITH 6;
