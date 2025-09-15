INSERT INTO usuarios (role, nome, email, senha) 
VALUES  ('ADMIN', 'Administrador', 'admin@example.com', '$2a$10$7TD.VDKiQ3QUGrooJ0urU.AXV8gQ10u6bU5WdkkMkxUxYXReoEr2a'),
        ('USER', 'Bartholomew Kuma', 'bartholomew.kuma@pacifista.com', '$2a$12$oT8EDai39Z1UhC0Fhp2bYeWgr3TsGDVOIbKoQ0gha5iWtyY12v3oy');

INSERT INTO cabanas (nome, descricao, imagem_url, capacidade, area, preco, cidade, estado, nivel_acesso, proprietario_id)
VALUES ('Cabana Luminosa', 'Cabana na Serra da Mantiqueira', 'images/solo-luminosa-contra-arquitetura_3.jpg', 10, 500.0, 160.0, 'Luminosa', 'MG', 'DIFICIL', 1);

INSERT INTO reservas (status, usuario_id, cabana_id, preco_total, data_check_in, data_check_out)
VALUES ('CONFIRMADA', 1, 1, 480.0, '2024-07-01', '2024-07-04');