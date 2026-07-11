# evidence/

Coloca aquí (todas tomadas desde la **consola web de AWS** y Postman):

- `01_user_pool.png` — resumen de **tu** User Pool con el **User Pool ID**.
- `02_groups.png` — pestaña **Groups** con `ADMIN` y `USER`.
- `03_membership_admin.png` — usuario `admin_parking` mostrando su grupo `ADMIN`.
- `04_membership_user.png` — usuario `user_parking` mostrando su grupo `USER`.
- `05_app_client_domain.png` — App client + dominio **por defecto** de Cognito.
- `06_jwt_admin.png` — jwt.io del access_token de ADMIN con `cognito:groups`.
- `07_jwt_user.png` — jwt.io del access_token de USER con `cognito:groups`.
- `08_postman_available_200.png` — `GET /parking-spaces/available` sin token → 200.
- `09_postman_create_401.png` — `POST /parking-spaces` sin token → 401.
- `09b_postman_create_403_user.png` — `POST /parking-spaces` con token USER → 403.
- `09c_postman_create_201_admin.png` — `POST /parking-spaces` con token ADMIN → 201.
- `10_postman_entry_403_admin.png` — `POST /tickets/entry` con token ADMIN → 403.
- `10b_postman_entry_201_user.png` — `POST /tickets/entry` con token USER → 201.
- `coverage.png` — Run with Coverage de `TicketServiceTest` al 100% Line/Branch.
- `parking-roles.postman_collection.json` — colección exportada (ya incluida).

App local: `http://localhost:8787`  
PostgreSQL: `docker compose up -d` (puerto host **5433**).
