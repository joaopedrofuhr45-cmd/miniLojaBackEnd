-- Dados de exemplo (só no profile dev). original_price > price => aparece "% OFF" no front.
insert into products (name, description, price, original_price, stock, image_url, active, category_id)
select p.name, p.description, p.price, p.original_price, p.stock, null, true, c.id
from (values
    ('Produto 01', 'Descrição do produto 01.',  49.90,  59.90, 25, 'Categoria A'),
    ('Produto 02', 'Descrição do produto 02.',  89.90,   null, 10, 'Categoria A'),
    ('Produto 03', 'Descrição do produto 03.',  34.50,  44.50, 40, 'Categoria A'),
    ('Produto 04', 'Descrição do produto 04.', 129.00, 159.00,  8, 'Categoria B'),
    ('Produto 05', 'Descrição do produto 05.',  19.90,   null, 100,'Categoria B'),
    ('Produto 06', 'Descrição do produto 06.', 249.90, 299.90,  5, 'Categoria B'),
    ('Produto 07', 'Descrição do produto 07.',  74.90,   null, 30, 'Categoria C'),
    ('Produto 08', 'Descrição do produto 08.',  59.90,  79.90, 12, 'Categoria C'),
    ('Produto 09', 'Descrição do produto 09.', 199.00,   null,  3, 'Categoria C'),
    ('Produto 10', 'Descrição do produto 10.',  14.90,  19.90, 60, 'Categoria A'),
    ('Produto 11', 'Descrição do produto 11.',  99.90,   null, 15, 'Categoria B'),
    ('Produto 12', 'Descrição do produto 12.',  44.90,  54.90, 20, 'Categoria C')
) as p (name, description, price, original_price, stock, category_name)
join categories c on c.name = p.category_name;
