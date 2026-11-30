-- Troca as fotos com pessoas (V102/V103) por fotos só da peça (cabide, dobrada, flat lay), do Pexels (licença gratuita).
-- Migration nova porque V102/V103 já podem ter rodado. Só mexe em produtos que nenhum pedido usa.

delete from products p
where p.name in ('Conjunto de Treino Preto', 'Regata de Treino Preta', 'Camiseta Esportiva Bicolor', 'Camiseta Branca com Short de Treino', 'Conjunto Casual Branco e Azul', 'Regata Fitness Feminina Azul', 'Conjunto Fitness Branco e Azul', 'Jaqueta de Corrida Preta', 'Jaqueta Esportiva Cinza', 'Camiseta Branca Premium', 'Camiseta Preta Slim', 'Polo Listrada Azul', 'Moletom Careca Cinza', 'Suéter Cinza de Tricô')
  and not exists (select 1 from order_items oi where oi.product_id = p.id);

insert into products (name, description, price, original_price, stock, image_url, active, category_id)
select p.name, p.description, p.price, p.original_price, p.stock, p.image_url, true, c.id
from (values
    ('Camiseta Esportiva Preta', 'Camiseta preta de gola redonda e caimento reto. Leve e confortável para treinar ou usar no dia a dia.', 54.90, 69.90, 30, 'https://images.pexels.com/photos/8532616/pexels-photo-8532616.jpeg?auto=compress&cs=tinysrgb&w=800', 'Esportivo'),
    ('Camiseta Esportiva Branca', 'Camiseta branca clássica, gola redonda, macia e fácil de combinar.', 49.90, null, 35, 'https://images.pexels.com/photos/5746087/pexels-photo-5746087.jpeg?auto=compress&cs=tinysrgb&w=800', 'Esportivo'),
    ('Kit Camisetas Coloridas', 'Camisetas básicas em várias cores, dobradas e prontas para o dia a dia.', 129.90, 159.90, 15, 'https://images.pexels.com/photos/581087/pexels-photo-581087.jpeg?auto=compress&cs=tinysrgb&w=800', 'Camisetas'),
    ('Calça Jogger de Moletom', 'Calças de moletom confortáveis em preto e cinza, ideais para treino leve e descanso.', 119.90, 149.90, 20, 'https://images.pexels.com/photos/31961165/pexels-photo-31961165.jpeg?auto=compress&cs=tinysrgb&w=800', 'Esportivo'),
    ('Short Masculino Casual', 'Shorts masculinos em tons que vão do preto ao bege, leves para o calor.', 69.90, 89.90, 24, 'https://images.pexels.com/photos/30710041/pexels-photo-30710041.jpeg?auto=compress&cs=tinysrgb&w=800', 'Esportivo'),
    ('Moletom com Capuz Cinza', 'Moletom com capuz em tom cinza, macio e quentinho para a meia-estação.', 139.90, 169.90, 18, 'https://images.pexels.com/photos/9594679/pexels-photo-9594679.jpeg?auto=compress&cs=tinysrgb&w=800', 'Moletons e Tricôs'),
    ('Jaqueta Acolchoada Preta', 'Jaqueta preta acolchoada, protege do frio sem pesar.', 229.90, 289.90, 10, 'https://images.pexels.com/photos/6044973/pexels-photo-6044973.jpeg?auto=compress&cs=tinysrgb&w=800', 'Casacos'),
    ('Bermuda Jeans Azul Rasgada', 'Bermuda jeans azul com detalhes rasgados, visual casual para o verão.', 89.90, 109.90, 14, 'https://images.pexels.com/photos/4554337/pexels-photo-4554337.jpeg?auto=compress&cs=tinysrgb&w=800', 'Calças')
) as p(name, description, price, original_price, stock, image_url, category_name)
join categories c on c.name = p.category_name
where not exists (select 1 from products x where x.name = p.name);
