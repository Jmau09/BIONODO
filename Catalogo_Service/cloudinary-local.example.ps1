$env:STORAGE_PROVIDER = "cloudinary"

# Opcion 1: usar la URL completa que da Cloudinary
$env:CLOUDINARY_URL = "cloudinary://TU_API_KEY:TU_API_SECRET@TU_CLOUD_NAME"

# Opcion 2: usar variables separadas (si prefieres no usar CLOUDINARY_URL)
# $env:CLOUDINARY_CLOUD_NAME = "TU_CLOUD_NAME"
# $env:CLOUDINARY_API_KEY = "TU_API_KEY"
# $env:CLOUDINARY_API_SECRET = "TU_API_SECRET"

$env:CLOUDINARY_FOLDER_PREFIX = "bionodo"

Write-Host "Variables de Cloudinary cargadas para esta terminal."
Write-Host "Ahora inicia Catalogo_Service desde esta misma sesion."
