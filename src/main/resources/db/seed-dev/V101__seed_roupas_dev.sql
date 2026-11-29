-- Seed de roupas (só no profile dev). Substitui os "Produto 01..12" do V100 por produtos de verdade.
-- Imagens: fotos do Pexels (https://www.pexels.com, licença gratuita), carregadas direto da CDN deles.
-- original_price > price => aparece "% OFF" no front. Um produto está com estoque 0 de propósito.

-- 1) remove os placeholders (só os que nenhum pedido usa)
delete from products p
where p.name ~ '^Produto [0-9]{2}$'
  and not exists (select 1 from order_items oi where oi.product_id = p.id);

delete from categories c
where c.name in ('Categoria A', 'Categoria B', 'Categoria C')
  and not exists (select 1 from products p where p.category_id = c.id);

-- 2) categorias
insert into categories (name) values
    ('Camisetas'),
    ('Camisas'),
    ('Calças'),
    ('Moletons e Tricôs'),
    ('Vestidos'),
    ('Casacos')
on conflict (name) do nothing;

-- 3) produtos
insert into products (name, description, price, original_price, stock, image_url, active, category_id)
select p.name, p.description, p.price, p.original_price, p.stock, p.image_url, true, c.id
from (values
    ('Camiseta Básica Branca', 'Camiseta de algodão com gola redonda e caimento reto. Combina com tudo.', 49.90, 59.90, 40, 'https://images.pexels.com/photos/6786616/pexels-photo-6786616.jpeg?auto=compress&cs=tinysrgb&w=800', 'Camisetas'),
    ('Camiseta Básica Preta', 'Algodão macio, gola redonda. Peça curinga do dia a dia.', 49.90, null, 35, 'https://images.pexels.com/photos/8532638/pexels-photo-8532638.jpeg?auto=compress&cs=tinysrgb&w=800', 'Camisetas'),
    ('Camiseta Oversized Off-White', 'Modelagem ampla e ombro caído, para um visual mais despojado.', 79.90, 99.90, 20, 'https://images.pexels.com/photos/8217483/pexels-photo-8217483.jpeg?auto=compress&cs=tinysrgb&w=800', 'Camisetas'),
    ('Camisa Social Azul', 'Camisa de botões em tecido leve, ideal para trabalho e ocasiões especiais.', 119.90, 149.90, 15, 'https://images.pexels.com/photos/2834009/pexels-photo-2834009.jpeg?auto=compress&cs=tinysrgb&w=800', 'Camisas'),
    ('Camisa Casual Verde', 'Camisa de botões com caimento solto e cor versátil.', 99.90, null, 12, 'https://images.pexels.com/photos/8262224/pexels-photo-8262224.jpeg?auto=compress&cs=tinysrgb&w=800', 'Camisas'),
    ('Camisa Branca Manga Longa', 'Clássica camisa branca de manga longa, fácil de combinar.', 109.90, 129.90, 18, 'https://images.pexels.com/photos/11179160/pexels-photo-11179160.jpeg?auto=compress&cs=tinysrgb&w=800', 'Camisas'),
    ('Calça Jeans Slim Azul', 'Jeans com elastano, corte slim e lavagem azul média.', 159.90, 199.90, 25, 'https://images.pexels.com/photos/4109797/pexels-photo-4109797.jpeg?auto=compress&cs=tinysrgb&w=800', 'Calças'),
    ('Calça Jeans Reta Escura', 'Corte reto tradicional em jeans escuro, cinco bolsos.', 169.90, null, 18, 'https://images.pexels.com/photos/6764143/pexels-photo-6764143.jpeg?auto=compress&cs=tinysrgb&w=800', 'Calças'),
    ('Calça Jeans Lavagem Clara', 'Jeans de lavagem clara e toque macio para os dias quentes.', 149.90, 179.90, 10, 'https://images.pexels.com/photos/2129970/pexels-photo-2129970.jpeg?auto=compress&cs=tinysrgb&w=800', 'Calças'),
    ('Moletom Canguru Cinza', 'Moletom felpudo com bolso canguru, quentinho para o inverno.', 139.90, 169.90, 22, 'https://images.pexels.com/photos/9594667/pexels-photo-9594667.jpeg?auto=compress&cs=tinysrgb&w=800', 'Moletons e Tricôs'),
    ('Moletom com Capuz Preto', 'Moletom com capuz e cordão ajustável. Esgotado no momento.', 149.90, null, 0, 'https://images.pexels.com/photos/34582212/pexels-photo-34582212.jpeg?auto=compress&cs=tinysrgb&w=800', 'Moletons e Tricôs'),
    ('Suéter de Tricô Bege', 'Tricô macio em tom bege, ótimo para camadas.', 129.90, 159.90, 14, 'https://images.pexels.com/photos/5464589/pexels-photo-5464589.jpeg?auto=compress&cs=tinysrgb&w=800', 'Moletons e Tricôs'),
    ('Vestido Floral Midi', 'Vestido midi com estampa floral e tecido fluido.', 189.90, 229.90, 9, 'https://images.pexels.com/photos/5699244/pexels-photo-5699244.jpeg?auto=compress&cs=tinysrgb&w=800', 'Vestidos'),
    ('Vestido Transparente de Festa', 'Vestido leve com tecido translúcido para ocasiões especiais.', 219.90, null, 6, 'https://images.pexels.com/photos/6046220/pexels-photo-6046220.jpeg?auto=compress&cs=tinysrgb&w=800', 'Vestidos'),
    ('Vestido Colorido de Verão', 'Vestido solto e colorido, perfeito para o calor.', 129.90, 159.90, 16, 'https://images.pexels.com/photos/36200256/pexels-photo-36200256.jpeg?auto=compress&cs=tinysrgb&w=800', 'Vestidos'),
    ('Jaqueta Puffer Colorida', 'Jaqueta acolchoada que protege do frio sem pesar.', 249.90, 299.90, 8, 'https://images.pexels.com/photos/16170/pexels-photo-16170.jpeg?auto=compress&cs=tinysrgb&w=800', 'Casacos'),
    ('Jaqueta Casual Bege', 'Jaqueta leve de cor neutra para meia-estação.', 199.90, null, 11, 'https://images.pexels.com/photos/7679725/pexels-photo-7679725.jpeg?auto=compress&cs=tinysrgb&w=800', 'Casacos'),
    ('Casaco de Inverno Preto', 'Casaco longo e encorpado para os dias mais frios.', 279.90, 349.90, 5, 'https://images.pexels.com/photos/6045058/pexels-photo-6045058.jpeg?auto=compress&cs=tinysrgb&w=800', 'Casacos')
) as p (name, description, price, original_price, stock, image_url, category_name)
join categories c on c.name = p.category_name;
