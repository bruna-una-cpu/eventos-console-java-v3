# Sistema de Eventos (Console Java) — V3 (robusto)

**O que muda nesta versão?**
- Os arquivos **`events.data`** e **`user.data`** são salvos em uma pasta fixa dentro do seu usuário:
  - Windows: `C:\Users\SEU_USUARIO\.eventosconsole\`
  - Linux/Mac: `/home/SEU_USUARIO/.eventosconsole/`
- Se os arquivos **não existirem**, o sistema **cria automaticamente**.
- Assim, não aparece mais “arquivo não encontrado”.

## Como rodar (IntelliJ – mais simples)
1. `File > Open…` → selecione a pasta `eventos-console-java-v3` → **Trust Project**.
2. Se pedir, clique em **Setup SDK** e escolha seu JDK (ex.: `C:\Program Files\Java\jdk-24.0.2`).
3. Abra `src/Main.java` → clique no botão **▶ Run** ao lado de `public class Main`.

## Como rodar (Windows, terminal)
```bat
cd C:\Users\SEU_USUARIO\Downloads\eventos-console-java-v3
mkdir out 2>nul
javac --source-path src -d out src\Main.java
java -cp out Main
```
