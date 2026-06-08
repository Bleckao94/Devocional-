package com.example.data

data class Devotional(
    val title: String,
    val verseRef: String,
    val verseText: String,
    val reflection: String,
    val application: String,
    val guidedPrayer: String,
    val mood: String
)

object DevotionalData {
    val devotionals = mapOf(
        "Ansioso" to Devotional(
            title = "Acalmando a Tempestade da Alma",
            verseRef = "Filipenses 4:6-7",
            verseText = "Não andeis ansiosos de coisa alguma; em tudo, porém, sejam conhecidas diante de Deus as vossas petições, pela oração e pela súplica, com ações de graças.",
            reflection = "A ansiedade sussurra que estamos sozinhos e que o amanhã está fora de controle. No entanto, Deus nos convida a transformar nossas preocupações em conversas silenciosas com Ele. Quando oramos agradecendo, mudamos o foco do problema para a grandeza do Criador.",
            application = "Hoje, sempre que o coração acelerar, pare por 10 segundos, respire fundo e sussurre: 'Senhor, eu entrego este cuidado em tuas mãos.'",
            guidedPrayer = "Pai celestial, acolhe o meu coração inquieto. Eu confesso minhas preocupações e decido confiar no Teu cuidado paterno. Substitui o meu medo pela Tua paz inexplicável. Amém.",
            mood = "Ansioso"
        ),
        "Cansado" to Devotional(
            title = "O Descanso do Pastor",
            verseRef = "Salmo 23:1-2",
            verseText = "O Senhor é o meu pastor; nada me faltará. Deitar-me faz em verdes pastos, guia-me mansamente a águas tranquilas.",
            reflection = "O cansaço muitas vezes nos faz sentir que andar com Deus é um peso a mais. Mas Ele não é um cobrador; Ele é o Pastor que nos convida ao repouso. O verdadeiro descanso não é a inatividade física, mas a confiança de que Ele está guardando a nossa vida.",
            application = "Separe 5 minutos após este devocional para fechar os olhos em completo silêncio, sem olhar para telas, apenas repousando na presença de Cristo.",
            guidedPrayer = "Jesus querido, eu me sinto esgotado. Minhas forças se limitaram estruturalmente. Eu me deito em Teus verdes pastos agora. Renova minha mente, acalma minha alma e restaura o meu vigor. Amém.",
            mood = "Cansado"
        ),
        "Sem Direção" to Devotional(
            title = "A Lâmpada para os Meus Pés",
            verseRef = "Salmo 119:105",
            verseText = "Lâmpada para os meus pés é tua palavra e luz, para o meu caminho.",
            reflection = "Na antiguidade, as lâmpadas de azeite iluminavam apenas o espaço de um único passo de cada vez. Deus raramente nos revela o roteiro do ano inteiro; Ele prefere iluminar o nosso próximo passo, ensinando-nos a caminhar em dependência diária.",
            application = "Em vez de tentar resolver todo o futuro hoje, pergunte a Deus: 'Qual é o passo de obediência e amor que devo dar nas próximas horas?'",
            guidedPrayer = "Senhor, o horizonte parece nublado. Eu não sei qual caminho seguir. Pai, ilumina meus pés. Dá-me sabedoria para decidir hoje sob o conselho da Tua santa Palavra. Guia-me. Amém.",
            mood = "Sem Direção"
        ),
        "Em Paz" to Devotional(
            title = "Firmados na Rocha Inabalável",
            verseRef = "Isaías 26:3",
            verseText = "Tu conservarás em paz vigorosa aquele cujo pensamento está firme em ti; porque ele confia em ti.",
            reflection = "Estar em paz é uma dádiva maravilhosa. É o momento perfeito para consolidar nossas raízes espirituais. A paz perfeita nasce de manter a nossa mente fixada no caráter imutável de Deus, independentemente das circunstâncias ao redor.",
            application = "Aproveite este dia tranquilo para abençoar alguém. Escreva uma mensagem de encorajamento para um amigo que está passando por lutas.",
            guidedPrayer = "Deus amado, eu Te agradeço pela paz que inunda o meu coração hoje. Que esta serenidade sirva de cura para os que me cercam e que minha confiança permaneça inabalada em Ti. Amém.",
            mood = "Em Paz"
        ),
        "Grato" to Devotional(
            title = "O Altar da Ação de Graças",
            verseRef = "Salmo 103:2",
            verseText = "Bendiga, minha alma, ao Senhor, e não se esqueça de nenhum de seus benefícios.",
            reflection = "O esquecimento é o inimigo da fé. Quando nos esquecemos do que Deus já fez, tornamo-nos murmuradores. A gratidão cultiva um solo fértil para milagres futuros e nos recorda que fomos ricamente agraciados pelo amor incondicional do Pai.",
            application = "Escreva três coisas específicas pelas quais você é profundamente grato a Deus hoje e dedique sua próxima oração exclusivamente a agradecê-las.",
            guidedPrayer = "Senhor Deus, Tu és infinitamente bom! Minha boca transborda de louvor ao lembrar de onde me tiraste e de como tens cuidado de mim. Toda glória a Ti pela Tua fidelidade diária. Amém.",
            mood = "Grato"
        )
    )

    val defaultDevotional = Devotional(
        title = "Permanecendo na Videira",
        verseRef = "João 15:5",
        verseText = "Eu sou a videira; vós, as varas. Quem permanece em mim, e eu nele, esse dá muito fruto; porque sem mim nada podeis fazer.",
        reflection = "O segredo do crescimento espiritual não é o esforço frenético, mas a permanência. Assim como um ramo não se esforça para produzir frutos, mas apenas permanece conectado à árvore, nós florescemos naturalmente quando nossa vida está mergulhada em Jesus diariamente.",
        application = "Reserve momentos de silêncio consciente ao longo do dia para se lembrar: 'Jesus é a videira, eu sou um ramo. Eu posso descansar Nele'.",
        guidedPrayer = "Jesus, conecta-me mais profundamente a Ti hoje. Eu admito minha incapacidade de viver de forma justa por minhas próprias forças. Que a Tua seiva de vida flua em mim e gere frutos. Amém.",
        mood = "Geral"
    )

    fun getDevotionalForMood(mood: String?): Devotional {
        return devotionals[mood] ?: defaultDevotional
    }
}
