-- Mais variedade (só profile dev): calçados e acessórios, mais jeans, vestido, tricô e camisas.
-- Fotos só da peça, do Pexels (licença gratuita). Não duplica se rodar de novo (confere pelo nome).

insert into categories (name) values ('Calçados'), ('Acessórios')
on conflict (name) do nothing;

insert into products (name, description, price, original_price, stock, image_url, active, category_id)
select p.name, p.description, p.price, p.original_price, p.stock, p.image_url, true, c.id
from (values
    ('Tênis Esportivo Branco', 'Tênis branco com cabedal respirável e solado confortável, para treino e para o dia a dia.', 249.90, 299.90, 18, 'https://images.pexels.com/photos/1461048/pexels-photo-1461048.jpeg?auto=compress&cs=tinysrgb&w=800', 'Calçados'),
    ('Vestido Floral Branco, Azul e Amarelo', 'Vestido leve com estampa floral em branco, azul e amarelo, perfeito para o verão.', 169.90, 199.90, 10, 'https://images.pexels.com/photos/8386657/pexels-photo-8386657.jpeg?auto=compress&cs=tinysrgb&w=800', 'Vestidos'),
    ('Calça Jeans Tons de Azul', 'Calça jeans em tons de azul, modelagem confortável e tecido resistente.', 159.90, 189.90, 22, 'https://images.pexels.com/photos/4210863/pexels-photo-4210863.jpeg?auto=compress&cs=tinysrgb&w=800', 'Calças'),
    ('Calça Jeans Azul Clássica', 'Calça jeans azul de corte tradicional, boa para qualquer ocasião.', 149.90, null, 20, 'https://images.pexels.com/photos/4210866/pexels-photo-4210866.jpeg?auto=compress&cs=tinysrgb&w=800', 'Calças'),
    ('Boné Bege', 'Boné bege de aba curva e ajuste regulável. Combina com looks casuais.', 59.90, 79.90, 40, 'https://images.pexels.com/photos/18978986/pexels-photo-18978986.jpeg?auto=compress&cs=tinysrgb&w=800', 'Acessórios'),
    ('Mochila Preta Urbana', 'Mochila preta com bom espaço, ideal para trabalho, estudo e viagens curtas.', 139.90, 169.90, 15, 'https://images.pexels.com/photos/18999337/pexels-photo-18999337.jpeg?auto=compress&cs=tinysrgb&w=800', 'Acessórios'),
    ('Suéter de Tricô Tons Neutros', 'Suéteres de tricô macios em tons neutros, quentinhos para a meia-estação.', 129.90, 159.90, 16, 'https://images.pexels.com/photos/14641438/pexels-photo-14641438.jpeg?auto=compress&cs=tinysrgb&w=800', 'Moletons e Tricôs'),
    ('Camisa Casual Tons Neutros', 'Camisas casuais em tons neutros, fáceis de combinar com jeans e calças de alfaiataria.', 109.90, null, 14, 'https://images.pexels.com/photos/10558182/pexels-photo-10558182.jpeg?auto=compress&cs=tinysrgb&w=800', 'Camisas'),
    ('Camiseta Colorida Básica', 'Camisetas básicas em cores variadas, algodão macio e caimento reto.', 44.90, 54.90, 45, 'https://images.pexels.com/photos/26601197/pexels-photo-26601197.jpeg?auto=compress&cs=tinysrgb&w=800', 'Camisetas')
) as p(name, description, price, original_price, stock, image_url, category_name)
join categories c on c.name = p.category_name
where not exists (select 1 from products x where x.name = p.name);
