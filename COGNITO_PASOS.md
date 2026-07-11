# Pasos Cognito (consola web AWS) — hazlo tú

Región: **us-east-1**. Todo por la consola web (sin CLI).

## 1. Crear User Pool

1. AWS Console → **Cognito** → **Create user pool**
2. Sign-in: **User name**
3. MFA: **No MFA**
4. Self-service sign-up: puedes deshabilitarlo
5. App client: **Public client** (sin client secret)
6. Nombre: `parking-roles-pool`
7. Create → copia el **User Pool ID** (`us-east-1_XXXXXXXXX`)

## 2. Actualizar application.yaml

En `src/main/resources/application.yaml` reemplaza:

```yaml
issuer-uri: https://cognito-idp.us-east-1.amazonaws.com/us-east-1_XXXXXXXXX
```

por tu User Pool ID real.

## 3. Dominio por defecto + Hosted UI

1. App integration → **Domain**: usa el dominio **por defecto** (`.auth.us-east-1.amazoncognito.com`). No crees custom domain.
2. App client → Hosted UI / Login pages:
   - Callback URL: `https://example.com`
   - OAuth: marca **Implicit** (`response_type=token`) o Authorization code
   - Scopes: `openid`, `email`, `profile`
3. Guarda.

## 4. Grupos (nombres exactos)

Groups → Create group:

- **ADMIN** — Puede crear espacios
- **USER** — Puede registrar entrada/salida

## 5. Usuarios y membresías

Users → Create user (password permanente, Don't send invitation):

| Usuario | Grupo |
|---------|-------|
| `admin_parking` | ADMIN |
| `user_parking` | USER |

En cada usuario → Group memberships → Add user to group.

## 6. Obtener access_token

Abre View Hosted UI o arma:

```
https://TU-DOMINIO.auth.us-east-1.amazoncognito.com/login?client_id=TU_CLIENT_ID&response_type=token&scope=openid+email+profile&redirect_uri=https://example.com
```

1. Login con `admin_parking` → en la URL copia `access_token=...` (**no** el `id_token`)
2. Pégalo en https://jwt.io → debe verse `"cognito:groups": ["ADMIN"]`
3. Repite con `user_parking` → `"cognito:groups": ["USER"]`

## 7. Capturas para evidence/

Guarda en `evidence/` (ver `evidence/README.md`):

- User Pool con ID
- Groups ADMIN y USER
- Membresía admin_parking y user_parking
- App client + dominio por defecto
- jwt.io de ambos tokens
