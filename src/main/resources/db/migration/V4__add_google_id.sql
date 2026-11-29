-- Login com Google: "sub" é o identificador estável da conta Google (o e-mail pode mudar).
alter table users add column google_id varchar(64) unique;
