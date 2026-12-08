-- Dados iniciais (dev/test)
insert into fornecedor (nome, cnpj, telefone, email) values('Kabum', '12345678901234', '123456789', 'contato@kabum.com');
insert into fornecedor (nome, cnpj, telefone, email) values('Terabyte', '98765432109876', '987654321', 'contato@terabyte.com');

insert into marca (nome, paisOrigem) values('Logitech', 'Suíça');
insert into marca (nome, paisOrigem) values('Pulsar', 'Estados Unidos');
insert into marca (nome, paisOrigem) values('Redragon', 'China');
insert into marca (nome, paisOrigem) values('MotoSpeed', 'China');

insert into sensor (nome, fabricante) values('PAW3395', 'PixArt');
insert into sensor (nome, fabricante) values('PAW3325', 'PixArt');
insert into sensor (nome, fabricante) values('HERO 25K', 'Logitech');

insert into mouse (marca_id, modelo, preco, estoque, fornecedor_id, sensor_id, tipo_switch, tipo_mouse) values(1, 'G203', 149.90, 25, 1, 3, 'OPTICAL', 'PADRAO');
insert into mouse (marca_id, modelo, preco, estoque, fornecedor_id, sensor_id, tipo_switch, tipo_mouse) values(2, 'PS-100', 349.90, 15, 2, 1, 'MAGNETICO', 'PADRAO');
insert into mouse (marca_id, modelo, preco, estoque, fornecedor_id, sensor_id, tipo_switch, tipo_mouse) values(3, 'M650', 199.90, 30, 1, 2, 'OPTICAL', 'PADRAO');
insert into mouse (marca_id, modelo, preco, estoque, fornecedor_id, sensor_id, tipo_switch, tipo_mouse) values(4, 'X6', 229.90, 10, 2, 2, 'OPTICAL', 'PADRAO');

-- Mouse é abstrato: os mouses padrão ficam na tabela da subclasse MousePadrao
insert into MousePadrao (id) select id from Mouse where tipo_mouse = 'PADRAO';

-- Usuários de teste (senha em texto: 123456)
insert into usuario (email, senha_hash, perfil) values('admin@mouse.com', '$2a$10$PRQAf47D2iNa0N18V6yceuHdMBQO2SAE.XtQdQRZPERUjozs4r.7q', 'ADMIN');
insert into usuario (email, senha_hash, perfil) values('cliente@mouse.com', '$2a$10$PRQAf47D2iNa0N18V6yceuHdMBQO2SAE.XtQdQRZPERUjozs4r.7q', 'CLIENTE');

insert into cliente (nome, cpf, telefone, data_nascimento, usuario_id) values('Cliente Teste', '52998224725', '63999998888', '1998-05-15', 2);
insert into enderecocliente (cep, logradouro, numero, complemento, bairro, cidade, estado, cliente_id) values('77001000', 'Quadra 104 Sul', '10', 'Casa 1', 'Plano Diretor Sul', 'Palmas', 'TO', 1);

-- Vitrine: um mouse GAMER (com base de carregamento) e um ERGONOMICO vertical sem estoque
insert into basecarregamento (modelo, potenciawatts, tipoconexao) values('Powerplay 2', 5, 'USB-C');
insert into mouse (marca_id, modelo, preco, estoque, fornecedor_id, sensor_id, tipo_switch, tipo_mouse, base_carregamento_id) values(1, 'G Pro X Superlight 2', 899.90, 12, 1, 3, 'OPTICAL', 'GAMER', 1);
insert into mousegamer (id, dpimaximo, taxapollinghz) select id, 32000, 2000 from mouse where modelo = 'G Pro X Superlight 2';
insert into mouse (marca_id, modelo, preco, estoque, fornecedor_id, sensor_id, tipo_switch, tipo_mouse) values(3, 'M806 Vertical', 179.90, 0, 2, 2, 'OPTICAL', 'ERGONOMICO');
insert into mouseergonomico (id, vertical) select id, true from mouse where modelo = 'M806 Vertical';

-- Lista de desejos do Cliente Teste com o mouse X6 (id 4)
insert into listadesejo (cliente_id) values(1);
insert into lista_desejo_mouse (lista_desejo_id, mouse_id) values(1, 4);
