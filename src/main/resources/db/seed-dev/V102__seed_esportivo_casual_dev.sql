-- Seed extra (só no profile dev): roupas esportivas e casuais em preto, branco, azul e cinza.
-- Imagens: fotos do Unsplash (https://unsplash.com, licença gratuita), carregadas direto da CDN deles.
-- Não mexe na V101: só acrescenta. Rodar de novo não duplica (confere pelo nome).

insert into categories (name) values ('Esportivo')
on conflict (name) do nothing;

insert into products (name, description, price, original_price, stock, image_url, active, category_id)
select p.name, p.description, p.price, p.original_price, p.stock, p.image_url, true, c.id
from (values
    ('Conjunto de Treino Preto', 'Camiseta e short pretos em tecido leve que seca rápido. Ideal para musculação e corrida.', 89.90, 119.90, 25, 'https://images.unsplash.com/photo-1592632789004?auto=format&fit=crop&w=800&q=80', 'Esportivo'),
    ('Regata de Treino Preta', 'Regata cavada para dar liberdade de movimento nos treinos mais intensos.', 44.90, null, 30, 'https://images.unsplash.com/photo-1589955791915?auto=format&fit=crop&w=800&q=80', 'Esportivo'),
    ('Camiseta Esportiva Bicolor', 'Camiseta esportiva preta e branca com tecido respirável.', 59.90, 74.90, 22, 'https://images.unsplash.com/photo-1602520628350?auto=format&fit=crop&w=800&q=80', 'Esportivo'),
    ('Camiseta Branca com Short de Treino', 'Conjunto branco e preto leve, bom para academia e para o dia a dia.', 79.90, 99.90, 18, 'https://images.unsplash.com/photo-1602100685181?auto=format&fit=crop&w=800&q=80', 'Esportivo'),
    ('Conjunto Casual Branco e Azul', 'Camiseta branca com short azul, confortável para o calor e para esporte leve.', 74.90, null, 16, 'https://images.unsplash.com/photo-1598468035830?auto=format&fit=crop&w=800&q=80', 'Esportivo'),
    ('Regata Fitness Feminina Azul', 'Regata azul com legging preta, tecido com elastano que acompanha o movimento.', 99.90, 129.90, 14, 'https://images.unsplash.com/photo-1606372952193?auto=format&fit=crop&w=800&q=80', 'Esportivo'),
    ('Conjunto Fitness Branco e Azul', 'Top branco e legging azul, cintura alta e boa sustentação.', 109.90, 139.90, 12, 'https://images.unsplash.com/photo-1593810451411?auto=format&fit=crop&w=800&q=80', 'Esportivo'),
    ('Jaqueta de Corrida Preta', 'Jaqueta leve e preta, quebra o vento nos treinos ao ar livre.', 159.90, 189.90, 10, 'https://images.unsplash.com/photo-1586919257548?auto=format&fit=crop&w=800&q=80', 'Esportivo'),
    ('Jaqueta Esportiva Cinza', 'Jaqueta cinza com calça preta, boa para aquecimento e para o dia a dia.', 149.90, null, 9, 'https://images.unsplash.com/photo-1631086682409?auto=format&fit=crop&w=800&q=80', 'Esportivo'),
    ('Camiseta Branca Premium', 'Algodão penteado, gola redonda e toque macio. Fica ótima com calça escura.', 64.90, 79.90, 28, 'https://images.unsplash.com/photo-1602107525858?auto=format&fit=crop&w=800&q=80', 'Camisetas'),
    ('Camiseta Preta Slim', 'Camiseta preta de corte slim, combina com jeans e com tênis.', 54.90, null, 32, 'https://images.unsplash.com/photo-1622519407650?auto=format&fit=crop&w=800&q=80', 'Camisetas'),
    ('Polo Listrada Azul', 'Polo com listras azuis e cinza, casual sem perder o capricho.', 99.90, 119.90, 15, 'https://images.unsplash.com/photo-1565688540139?auto=format&fit=crop&w=800&q=80', 'Camisas'),
    ('Moletom Careca Cinza', 'Moletom cinza de gola redonda, macio por dentro.', 129.90, 159.90, 17, 'https://images.unsplash.com/photo-1570750025801?auto=format&fit=crop&w=800&q=80', 'Moletons e Tricôs'),
    ('Suéter Cinza de Tricô', 'Suéter cinza de manga longa, quentinho para meia-estação.', 119.90, null, 13, 'https://images.unsplash.com/photo-1606909684983?auto=format&fit=crop&w=800&q=80', 'Moletons e Tricôs')
) as p(name, description, price, original_price, stock, image_url, category)
join categories c on c.name = p.category
where not exists (select 1 from products x where x.name = p.name);
