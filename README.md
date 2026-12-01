# Generative Text Steganography (StealthCom)

![CI](../../actions/workflows/ci.yml/badge.svg)

Hides a secret message inside generated, innocent-looking cover text. A shared codebook maps characters to words; a Markov-chain model writes the surrounding filler. Java Swing GUI + CLI. **No external dependencies.**

GRIET Lab On Board (G-LOB) micro project, Dept. of CSE, Gokaraju Rangaraju Institute of Engineering and Technology.

**Team:** Bheemreddy Poojitha (22241A0512), Tumma Anusha (22241A0561), Mentapally Vaishnavi (22241A0546), Sudini Sanjana Reddy (22241A0556)
**Guides:** Tabitha Indupalli, V. Jyothi (Assistant Professors)

## Features
- Several words per symbol, so the same secret gives a different cover text every run
- Filler sentences are guaranteed free of codebook words, so extraction never reads false symbols
- Supports A-Z, 0-9, spaces and `. , ? ! - :`
- Signal words sit inside natural template sentences
- Built-in sample corpus if `corpus.txt` is missing
- GUI (copy, clear, sentence count) and CLI
- Self-test (600 round trips + hostile-corpus test) and GitHub Actions CI

## Requirements
JDK 8 or higher.

## Build and run
```
javac -d out src/*.java
java -cp out StealthCom
```

CLI:
```
java -cp out StealthCom hide "MEET AT 10"
java -cp out StealthCom extract "<paste cover text>"
java -cp out StealthCom selftest
```
Run from the project root (needs `codebook.json` in the working directory).

## Files
| File | Role |
|---|---|
| `src/Codebook.java` | loads codebook, encode/decode |
| `src/TextGenerator.java` | Markov chain, cover text, codebook-word filter |
| `src/StegoManager.java` | links GUI to backend |
| `src/StealthComGUI.java` | Swing GUI |
| `src/StealthCom.java` | entry point (GUI / CLI) |
| `src/SelfTest.java` | round-trip tests |
| `codebook.json` | shared secret; sender and receiver need identical copies |
| `corpus.txt` | training text; replace with a large book (e.g. Moby Dick) for better output |

## Codebook rules
Words must be unique, lowercase letters only, one per token. Key `_` means space. Use rarer words: very common words get filtered out of the filler text.

## Limitations
Cover text is statistically odd and a human or language-model detector may flag it. The codebook is the only secret, so anyone who obtains it can extract the message. Educational project, not production security.
