// Los tres contenedores. Se despliega después de subir las imágenes al registro.
param location string = resourceGroup().location
param acrName string
param storageName string
param mysqlHost string
param mysqlUser string = 'envedaadmin'
@secure()
param mysqlPassword string
@secure()
param jwtSecret string
param mailUsername string
@secure()
param mailPassword string
param tag string
param backendTag string = 'v2'
param detectorTag string = 'yolo26'

resource identity 'Microsoft.ManagedIdentity/userAssignedIdentities@2023-01-31' existing = {
  name: 'enveda-identity'
}
resource env 'Microsoft.App/managedEnvironments@2024-03-01' existing = {
  name: 'enveda-env'
}
resource storage 'Microsoft.Storage/storageAccounts@2023-05-01' existing = {
  name: storageName
}

var registry = '${acrName}.azurecr.io'

resource detector 'Microsoft.App/containerApps@2024-03-01' = {
  name: 'detector'
  location: location
  identity: {
    type: 'UserAssigned'
    userAssignedIdentities: { '${identity.id}': {} }
  }
  properties: {
    managedEnvironmentId: env.id
    configuration: {
      // Solo accesible desde el backend
      ingress: { external: false, targetPort: 8000, allowInsecure: true }
      registries: [{ server: registry, identity: identity.id }]
    }
    template: {
      containers: [
        {
          name: 'detector'
          image: '${registry}/detector:${detectorTag}'
          resources: { cpu: json('2.0'), memory: '4Gi' }
        }
      ]
      scale: { minReplicas: 0, maxReplicas: 1 }
    }
  }
}

resource backend 'Microsoft.App/containerApps@2024-03-01' = {
  name: 'backend'
  location: location
  identity: {
    type: 'UserAssigned'
    userAssignedIdentities: { '${identity.id}': {} }
  }
  properties: {
    managedEnvironmentId: env.id
    configuration: {
      // Solo accesible desde el frontend
      ingress: { external: false, targetPort: 8080, allowInsecure: true }
      registries: [{ server: registry, identity: identity.id }]
      secrets: [
        { name: 'db-password', value: mysqlPassword }
        { name: 'jwt-secret', value: jwtSecret }
        { name: 'mail-password', value: mailPassword }
      ]
    }
    template: {
      containers: [
        {
          name: 'backend'
          image: '${registry}/backend:${backendTag}'
          resources: { cpu: json('1.0'), memory: '2Gi' }
          env: [
            { name: 'DB_URL', value: 'jdbc:mysql://${mysqlHost}:3306/sistemagestion?sslMode=REQUIRED' }
            { name: 'DB_USERNAME', value: mysqlUser }
            { name: 'DB_PASSWORD', secretRef: 'db-password' }
            { name: 'JWT_SECRET', secretRef: 'jwt-secret' }
            { name: 'FASTAPI_URL', value: 'http://${detector.name}' }
            { name: 'MAIL_USERNAME', value: mailUsername }
            { name: 'MAIL_PASSWORD', secretRef: 'mail-password' }
            { name: 'AZURE_STORAGE_ENDPOINT', value: storage.properties.primaryEndpoints.blob }
            { name: 'AZURE_CLIENT_ID', value: identity.properties.clientId }
          ]
        }
      ]
      // 0 = se apaga sin uso; la primera visita tarda más mientras arranca
      scale: { minReplicas: 0, maxReplicas: 1 }
    }
  }
}

resource frontend 'Microsoft.App/containerApps@2024-03-01' = {
  name: 'frontend'
  location: location
  identity: {
    type: 'UserAssigned'
    userAssignedIdentities: { '${identity.id}': {} }
  }
  properties: {
    managedEnvironmentId: env.id
    configuration: {
      ingress: { external: true, targetPort: 80 }
      registries: [{ server: registry, identity: identity.id }]
    }
    template: {
      containers: [
        {
          name: 'frontend'
          image: '${registry}/frontend:${tag}'
          resources: { cpu: json('0.25'), memory: '0.5Gi' }
          env: [{ name: 'BACKEND_URL', value: 'http://${backend.name}' }]
        }
      ]
      scale: { minReplicas: 0, maxReplicas: 1 }
    }
  }
}

output url string = 'https://${frontend.properties.configuration.ingress.fqdn}'
