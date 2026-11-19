package com.neoenergia.neodemanda.motor.norma;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.neoenergia.neodemanda.motor.excecao.CoberturaNormativaException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tabela11ETabela12Test {

	@ParameterizedTest(name = "{0} BTU/h -> {1} kVA")
	@CsvSource({
			"7500, 1.10",
			"9000, 1.55",
			"10000, 1.65",
			"12000, 1.90",
			"15000, 2.10",
			"18000, 2.86",
			"21000, 3.08",
			"30000, 4.00",
			"41000, 5.50",
			"60000, 9.00"
	})
	@DisplayName("Tabela 11 converte todas as capacidades nominais de BTU/h para kVA")
	void tabela11ConverteCapacidades(String btu, String kvaEsperado) {
		Tabela11CondicionadoresAr linha = Tabela11CondicionadoresAr.porBtuH(new BigDecimal(btu));
		assertEquals(0, new BigDecimal(kvaEsperado).compareTo(linha.potenciaKva()));
	}

	@ParameterizedTest(name = "{0} aparelhos -> comercial {1}, residencial {2}")
	@CsvSource({
			"1, 1.00, 1.00",
			"10, 1.00, 1.00",
			"11, 0.90, 0.86",
			"20, 0.90, 0.86",
			"21, 0.82, 0.80",
			"30, 0.82, 0.80",
			"31, 0.80, 0.78",
			"40, 0.80, 0.78",
			"41, 0.77, 0.75",
			"50, 0.77, 0.75",
			"51, 0.75, 0.70",
			"75, 0.75, 0.70",
			"76, 0.75, 0.65",
			"100, 0.75, 0.65",
			"101, 0.75, 0.60"
	})
	@DisplayName("Tabela 12 retorna os fatores comercial e residencial corretos para todas as faixas")
	void tabela12RetornaFatoresPorFaixa(int quantidade, String comercial, String residencial) {
		Tabela12FatorDemandaAr faixa = Tabela12FatorDemandaAr.porQuantidade(quantidade);
		assertEquals(0, new BigDecimal(comercial).compareTo(faixa.fatorComercial()));
		assertEquals(0, new BigDecimal(residencial).compareTo(faixa.fatorResidencial()));
	}

	@Test
	@DisplayName("Tabela 12 rejeita quantidade não positiva")
	void tabela12RejeitaZero() {
		CoberturaNormativaException erro = assertThrows(CoberturaNormativaException.class,
				() -> Tabela12FatorDemandaAr.porQuantidade(0));
		assertTrue(erro.getMessage().contains("Tabela 12"));
	}

}
