package br.com.minharotafalada

import java.text.Normalizer
import java.util.Locale

object CityStories {
    private fun key(value: String) = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "").lowercase(Locale.ROOT).trim()

    private val quick = mapOf(
        "barueri" to "Barueri faz parte da região metropolitana de São Paulo e se destaca pelo desenvolvimento empresarial e pela presença do bairro de Alphaville.",
        "osasco" to "Osasco cresceu com a expansão ferroviária e industrial da região oeste da Grande São Paulo. Hoje é um importante centro comercial e de serviços.",
        "sao paulo" to "São Paulo tornou-se a maior cidade do Brasil e teve papel central na industrialização, na cultura e na economia do país.",
        "carapicuiba" to "Carapicuíba integra a região metropolitana de São Paulo e tem raízes históricas ligadas à formação de aldeamentos coloniais."
    )

    private val full = mapOf(
        "barueri" to "Barueri tem uma história ligada à ocupação antiga do território paulista e ao crescimento da região oeste da Grande São Paulo. No século XX, a expansão urbana e a infraestrutura rodoviária impulsionaram sua transformação. Nas últimas décadas, a cidade ganhou destaque econômico com centros empresariais, especialmente na região de Alphaville. Essa combinação de história local, expansão urbana e atividade empresarial marca a identidade atual do município.",
        "osasco" to "A história de Osasco está ligada à ferrovia e à industrialização da região metropolitana de São Paulo. O povoamento se intensificou com a chegada de trabalhadores e indústrias, e o município conquistou autonomia política no século XX. Com o tempo, a indústria perdeu parte do protagonismo para o comércio e os serviços, mas a cidade manteve forte importância econômica e cultural na zona oeste metropolitana.",
        "sao paulo" to "A cidade de São Paulo surgiu a partir do colégio fundado pelos jesuítas em 1554. Durante séculos teve crescimento relativamente lento, mas ganhou força com a economia cafeeira, a imigração e a industrialização. Ao longo do século XX, tornou-se o principal centro financeiro e cultural do país, recebendo pessoas de diversas regiões do Brasil e do mundo. Essa diversidade aparece na arquitetura, na gastronomia, nos bairros e na vida cultural da cidade."
    )

    fun get(city: String, state: String, detail: Int): String {
        val normalized = key(city)
        val content = if (detail == 1) full[normalized] else quick[normalized]
        return content ?: "Ainda não temos uma história específica cadastrada para $city. Esta versão identifica o município pelo serviço de endereço do Android. O conteúdo histórico offline dessa cidade será incluído em uma atualização."
    }
}
