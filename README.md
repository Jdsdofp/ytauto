# YT Auto

WebView do YouTube para Android Auto — app mínimo, sem frescura.

## Funcionalidades

- Abre `youtube.com` direto no Android Auto
- User-agent Chrome desktop (evita bloqueio do YouTube)
- Botões voltar / recarregar / avançar
- Tela cheia automática ao reproduzir vídeo
- Persiste última URL visitada entre sessões

## Requisitos

- **Android 15+** no telefone (minSdk 35) — obrigatório para WebView no Android Auto
- Android Auto com **Fontes desconhecidas** habilitado (veja abaixo)

## Como compilar

1. Abra o projeto no **Android Studio Hedgehog** ou mais recente
2. `Build > Make Project`
3. `Build > Build Bundle(s) / APK(s) > Build APK(s)`
4. O APK estará em `app/build/outputs/apk/debug/app-debug.apk`

## Como instalar no Android Auto

### Habilitar Fontes Desconhecidas

1. Abra **Configurações do Android Auto** no celular
2. Role até o final e **toque 10 vezes em "Versão"**
3. Toque em **OK** no popup do modo desenvolvedor
4. Menu ⋮ (três pontos) → **Configurações de desenvolvedor**
5. Ative **Fontes desconhecidas**

### Instalar o APK

```bash
adb install app-debug.apk
```

Ou transfira o APK para o celular e instale manualmente.

## Estrutura

```
app/src/main/
├── java/com/ytauto/
│   └── MainActivity.kt        # Toda a lógica (WebView + fullscreen + navegação)
├── res/
│   ├── layout/activity_main.xml
│   ├── xml/automotive_app_desc.xml   # Necessário para CAR_LAUNCHER
│   ├── values/strings.xml
│   ├── values/themes.xml
│   └── drawable/              # Ícones de navegação
└── AndroidManifest.xml        # CAR_LAUNCHER + permissões
```

## Notas

- **DRM**: Widevine L3 apenas via WebView — qualidade máxima ~720p em conteúdo protegido
- **Tela dividida**: Android Auto não suporta split-screen nativo entre apps
- **Segurança**: Use somente estacionado ou como passageiro
