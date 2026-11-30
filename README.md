<div align="center">

<img src="docs/icone.png" width="120" alt="Ícone do Organizador Pro">

# Organizador Pro

**Seus arquivos soltos, organizados em um toque** 📂

Separa a bagunça da pasta Download (e de outras pastas) em subpastas por tipo, e deixa você conferir tudo depois.

[![Release](https://img.shields.io/github/v/release/wenesga/Organizador-Pro?color=33C48F&label=vers%C3%A3o)](https://github.com/wenesga/Organizador-Pro/releases/latest)
![Android](https://img.shields.io/badge/Android-11%2B-33C48F?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-44484F?logo=kotlin&logoColor=white)

<img src="docs/tela-inicio.png" width="31%" alt="Tela inicial, com o anel do total organizado, o botão Organizar e os cartões por categoria"> <img src="docs/tela-categorias.png" width="31%" alt="Tela de categorias, com a barra de espaço e os cartões de cada tipo"> <img src="docs/tela-arquivos.png" width="31%" alt="Tela de arquivos, com as pastas organizadas de uma origem">

</div>

---

## ✨ O que ele faz

Você escolhe as pastas, toca em **Organizar** e cada arquivo vai para a subpasta do tipo dele: Imagens, Vídeos, Músicas, Documentos e assim por diante.

### 🏠 Início

- 🍩 **Anel** com o total da última organização, na mesma ordem dos cartões.
- ✨ Botão **Organizar** e botão **Desfazer**, que devolve cada arquivo para onde estava.
- 🗂️ **Cartões por categoria**. Toque num cartão e veja o que foi movido, em **grade de miniaturas** (fotos, vídeos, capas de música e a primeira página de PDF) ou em lista.
- ⏰ **Automático**: organiza todo dia, no horário que você escolher.

### 🗃️ Categorias

- 📊 Barra com o espaço ocupado por cada tipo.
- ✏️ Toque numa categoria para mudar nome, extensões, ícone e cor. O **+** cria uma nova.
- 🔄 Menu **Restaurar** volta às categorias de fábrica.

### 📁 Pastas

- 📥 **Origem**: Download, DCIM, Movies, Pictures ou qualquer outra que você adicionar.
- 🎯 **Destino**: a mesma pasta da origem (padrão) ou uma só para tudo.
- ⚙️ Opções: **incluir subpastas** (apps como Instagram e Telegram deixam fotos em pastas próprias), **apagar pastas vazias** e **notificar ao terminar**.

### 🔎 Arquivos

Uma aba para voltar e conferir o que já foi organizado: **origem → pasta de cada tipo → arquivos**.

| Ação | Como |
|------|------|
| 👀 **Ver** | Miniaturas ou lista com ícone do tipo. APK mostra o ícone do próprio app. |
| 📂 **Abrir** | Toque no arquivo. APK abre o instalador do Android. **Abrir com** mostra a lista de apps. |
| ☑️ **Selecionar** | Segure um arquivo, ou segure e arraste o dedo sobre as miniaturas para marcar várias. |
| 📤 **Compartilhar, copiar e mover** | Barra de ações embaixo, para um ou vários arquivos. |
| ✏️ **Renomear e informações** | No menu **Mais**, com um arquivo marcado. |
| 🗑️ **Excluir** | Marque um ou vários e toque em **Excluir**. |
| 🎵 **Ouvir música** | Toque numa música: ela toca no próprio app, com capa, barra de progresso e play. |

## 📏 Como ele separa

- Só arquivos. A extensão **mais longa** ganha (`prj.xml` antes de `xml`).
- O que não tem categoria vai para **Outros**.
- Ignora arquivos ocultos, downloads em andamento (`.crdownload`, `.part`, `.tmp`) e arquivos alterados há menos de 1 minuto.
- Nome repetido vira `nome (1)`.
- Mover só troca o caminho, por isso é quase instantâneo.

## 🎨 Aparência

- 🌗 Tema **Sistema, Claro ou Escuro**.
- ⚫ **Sete fundos escuros** à escolha: Preto, Petróleo, Marinho, Vinho, Grafite, Verde e Roxo.
- 🌈 **Seis cores de destaque** (Azul, Azul-aço, Verde, Turquesa, Laranja e Cinza) e a **Automática**, que acompanha o papel de parede (Android 12+).
- ⚙️ **Configurações** em qualquer aba, pela engrenagem no topo.

## 💾 Backup

**Backup** e **Restaurar** das configurações (pastas, categorias e opções) num arquivo.

## 📥 Instalar

1. Baixe o APK mais recente em **[Releases](https://github.com/wenesga/Organizador-Pro/releases/latest)**.
2. Abra o arquivo no celular e permita a instalação de fontes externas, se o Android pedir.
3. Na primeira vez, conceda **Acesso a todos os arquivos**. É a única forma de o Android deixar um app mexer na pasta Download.

Requer **Android 11 ou mais novo**.

## 🛠️ Tecnologia

Kotlin · Jetpack Compose · Material 3 · DataStore · WorkManager · FileProvider

## 🔐 Privacidade

- Tudo acontece no aparelho. O app não tem servidor, conta nem internet.
- O acesso a todos os arquivos é usado só para mover, renomear e apagar o que você pediu.
- Nenhum dado é coletado ou enviado.

## 📄 Licença

[PolyForm Noncommercial 1.0.0](LICENSE): pode ver, usar e modificar para **uso não comercial**. **Vender ou usar em produto comercial não é permitido.**

---

<div align="center">

Feito com 💚 por [Wenes](https://github.com/wenesga)

</div>
