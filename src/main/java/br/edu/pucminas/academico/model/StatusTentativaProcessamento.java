package br.edu.pucminas.academico.model;

public enum StatusTentativaProcessamento {

    PROCESSAMENTO_INICIADO,
    PROCESSADO_COM_SUCESSO,
    FALHA_NA_TENTATIVA,
    ENVIADO_PARA_RETRY,
    ENVIADO_PARA_DLQ
}
