package com.magnata.oficina.util

object Templates {
    fun whatsappCurto(
        clienteNome: String,
        veiculoMarca: String,
        veiculoModelo: String,
        placa: String,
        dataEntrada: String,
        horaEntrada: String,
        dataSaida: String?,
        horaSaida: String?,
        servicosResumo: String,
        valorTotal: String,
        garantiaDias: Int?,
        proximaKm: Int?,
        proximaData: String?
    ): String = buildString {
        append("Olá $clienteNome! Aqui é da Magnata 🔧\n\n")
        append("Finalizamos o serviço do seu veículo $veiculoMarca $veiculoModelo (placa $placa).\n")
        append("Enviei em anexo a Ficha de Serviço com todos os detalhes.\n\n")
        append("Resumo:\n")
        append("• Entrada: $dataEntrada $horaEntrada\n")
        if (!dataSaida.isNullOrBlank() || !horaSaida.isNullOrBlank()) append("• Saída: ${dataSaida ?: ""} ${horaSaida ?: ""}\n")
        append("• Serviços: $servicosResumo\n")
        append("• Valor total: R$ $valorTotal\n")
        if (garantiaDias != null) append("• Garantia: $garantiaDias dias\n")
        if (proximaKm != null) append("• Próxima troca: $proximaKm km\n")
        if (!proximaData.isNullOrBlank()) append("• Próxima troca (data): $proximaData\n")
        append("\nQualquer dúvida é só chamar. Obrigado por confiar na Magnata!")
    }

    fun whatsappOrcamento(
        clienteNome: String,
        veiculoMarca: String,
        veiculoModelo: String,
        placa: String,
        itensLista: String,
        valorTotal: String,
        previsaoEntrega: String
    ): String = buildString {
        append("Olá $clienteNome! Segue o orçamento do $veiculoMarca $veiculoModelo ($placa).\n\n")
        append("Itens propostos:\n$itensLista\n\n")
        append("Valor total estimado: R$ $valorTotal\n")
        append("Previsão de entrega: $previsaoEntrega\n\n")
        append("Para aprovamos e dar andamento, responda com “APROVADO”.")
    }

    fun emailAssunto(placa: String, dataSaida: String?): String =
        "Magnata – Ficha de Serviço $placa – ${dataSaida ?: ""}"

    fun emailCorpoHtml(
        clienteNome: String,
        veiculoMarca: String,
        veiculoModelo: String,
        placa: String,
        dataEntrada: String,
        horaEntrada: String,
        dataSaida: String?,
        horaSaida: String?,
        valorTotal: String,
        garantiaDias: Int?,
        proximaKm: Int?,
        proximaData: String?
    ): String = buildString {
        append("Prezado(a) $clienteNome,<br><br>")
        append("Anexamos a <b>Ficha de Serviço</b> referente ao seu veículo <b>$veiculoMarca $veiculoModelo ($placa)</b>.<br><br>")
        append("<b>Resumo</b><br>")
        append("• Entrada: $dataEntrada $horaEntrada<br>")
        if (!dataSaida.isNullOrBlank() || !horaSaida.isNullOrBlank()) append("• Saída: ${dataSaida ?: ""} ${horaSaida ?: ""}<br>")
        append("• Valor total: <b>R$ $valorTotal</b><br>")
        if (garantiaDias != null) append("• Garantia: $garantiaDias dias<br>")
        if (proximaKm != null) append("• Próxima troca: $proximaKm km<br>")
        if (!proximaData.isNullOrBlank()) append("• Próxima troca (data): $proximaData<br>")
        append("<br>Permanecemos à disposição.<br><br>Atenciosamente,<br><b>Magnata</b><br>Fone: (11) 96046-0587")
    }
}

