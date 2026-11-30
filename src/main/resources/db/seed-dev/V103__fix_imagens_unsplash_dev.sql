-- Corrige as imagens da V102: os IDs do Unsplash estavam sem o sufixo (ex.: photo-1586919257548-66ec29b8c7ed).
-- É uma migration nova porque a V102 já pode ter rodado (editar migration aplicada quebra o checksum do Flyway).

update products p
set image_url = v.image_url
from (values
    ('Conjunto de Treino Preto', 'https://images.unsplash.com/photo-1592632789004-57d4354f2499?auto=format&fit=crop&w=800&q=80'),
    ('Regata de Treino Preta', 'https://images.unsplash.com/photo-1589955791915-526198ae4ee9?auto=format&fit=crop&w=800&q=80'),
    ('Camiseta Esportiva Bicolor', 'https://images.unsplash.com/photo-1602520628350-fbf9db1f02ae?auto=format&fit=crop&w=800&q=80'),
    ('Camiseta Branca com Short de Treino', 'https://images.unsplash.com/photo-1602100685181-6c4f7b6755ca?auto=format&fit=crop&w=800&q=80'),
    ('Conjunto Casual Branco e Azul', 'https://images.unsplash.com/photo-1598468035830-a363ccc5ee96?auto=format&fit=crop&w=800&q=80'),
    ('Regata Fitness Feminina Azul', 'https://images.unsplash.com/photo-1606372952193-27c80cb73d26?auto=format&fit=crop&w=800&q=80'),
    ('Conjunto Fitness Branco e Azul', 'https://images.unsplash.com/photo-1593810451411-0bf3756a1f10?auto=format&fit=crop&w=800&q=80'),
    ('Jaqueta de Corrida Preta', 'https://images.unsplash.com/photo-1586919257548-66ec29b8c7ed?auto=format&fit=crop&w=800&q=80'),
    ('Jaqueta Esportiva Cinza', 'https://images.unsplash.com/photo-1631086682409-40f7bf7b9e27?auto=format&fit=crop&w=800&q=80'),
    ('Camiseta Branca Premium', 'https://images.unsplash.com/photo-1602107525858-2de7d7cf21b3?auto=format&fit=crop&w=800&q=80'),
    ('Camiseta Preta Slim', 'https://images.unsplash.com/photo-1622519407650-3df9883f76a5?auto=format&fit=crop&w=800&q=80'),
    ('Polo Listrada Azul', 'https://images.unsplash.com/photo-1565688540139-3b8e4849436b?auto=format&fit=crop&w=800&q=80'),
    ('Moletom Careca Cinza', 'https://images.unsplash.com/photo-1570750025801-e2d9c487cf54?auto=format&fit=crop&w=800&q=80'),
    ('Suéter Cinza de Tricô', 'https://images.unsplash.com/photo-1606909684983-14c2662450fb?auto=format&fit=crop&w=800&q=80')
) as v(name, image_url)
where p.name = v.name;
