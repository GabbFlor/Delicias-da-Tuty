# Delícias da Tuty

## Configuração Inicial

Antes de executar a aplicação, crie um arquivo `.env` na raiz do projeto contendo as variáveis de ambiente necessárias.

---

## Execução do Projeto

### Ambiente de Desenvolvimento

Para subir a aplicação em ambiente de desenvolvimento:

```bash
docker compose up --build -d
```

URLs de acesso em desenvolvimento:
* Frontend: http://localhost
* Backend API: http://localhost/api
* Documentação Swagger: http://localhost/api/swagger-ui/index.html

---

### Ambiente de Produção

Para subir a aplicação em ambiente de produção apontando para o arquivo de composição correto:

```bash
docker compose -f docker-compose.prod.yml up --build -d
```

URLs de acesso em produção:
* Frontend: https://deliciasdatuty.com.br/
* Backend API: https://deliciasdatuty.com.br/api
* Documentação Swagger: https://deliciasdatuty.com.br/api/swagger-ui/index.html
