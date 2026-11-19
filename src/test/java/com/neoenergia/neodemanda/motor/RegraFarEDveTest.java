package com.neoenergia.neodemanda.motor;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.neoenergia.neodemanda.model.enums.TipoEdificacao;
import com.neoenergia.neodemanda.motor.entrada.ApartamentoEntrada;
import com.neoenergia.neodemanda.motor.entrada.CondicionadorArEntrada;
import com.neoenergia.neodemanda.motor.entrada.DadosEntradaCalculo;
import com.neoenergia.neodemanda.motor.entrada.EstacaoRecargaEntrada;
import com.neoenergia.neodemanda.motor.entrada.TipoConexaoRecarga;
import com.neoenergia.neodemanda.motor.entrada.UnidadePotenciaAr;
import com.neoenergia.neodemanda.motor.excecao.CoberturaNormativaException;
import com.neoenergia.neodemanda.motor.norma.Tabela11CondicionadoresAr;
import com.neoenergia.neodemanda.motor.norma.Tabela12FatorDemandaAr;
import com.neoenergia.neodemanda.motor.saida.Enquadramento;
import com.neoenergia.neodemanda.motor.saida.PassoCalculo;
import com.neoenergia.neodemanda.motor.saida.ResultadoCalculo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegraFarEDveTest {

	private final CalculadoraDemanda calculadora = new CalculadoraDemanda();

	@Test
	@DisplayName("FAR calcula demanda comercial de condicionadores em BTU/h conforme DIS-NOR-053 Exemplo 4 e DIS-NOR-030 Tabelas 11 e 12")
	void calcularFarComercialExemplo4() {
		DadosEntradaCalculo entrada = new DadosEntradaCalculo(
				TipoEdificacao.COMERCIAL,
				32,
				new BigDecimal("120.00"),
				false,
				List.of(),
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				List.of(),
				BigDecimal.ZERO,
				List.of(new CondicionadorArEntrada(new BigDecimal("12000"), UnidadePotenciaAr.BTU_H, 32)),
				List.of(),
				false);

		ResultadoCalculo resultado = calculadora.calcular(entrada);

		assertEquals(0, new BigDecimal("48.64").compareTo(resultado.far()));
		assertEquals(0, BigDecimal.ZERO.compareTo(resultado.acom()));
		assertEquals(0, new BigDecimal("48.64").compareTo(resultado.dc()));
		assertEquals(0, new BigDecimal("48.64").compareTo(resultado.ded()));
		assertEquals(Enquadramento.BAIXA_TENSAO, resultado.enquadramento());

		PassoCalculo passoFar = resultado.memoria().passos().stream()
				.filter(p -> "FAR".equals(p.idRegra()))
				.findFirst()
				.orElseThrow();
		assertTrue(passoFar.referenciasNormativas().contains(Tabela11CondicionadoresAr.referencia()));
		assertTrue(passoFar.referenciasNormativas().contains(Tabela12FatorDemandaAr.referencia()));
	}

	@Test
	@DisplayName("FAR calcula demanda comercial com condicionadores mistos em BTU/h e kVA direto somando quantidades para Tabela 12")
	void calcularFarComBtuEKvaDireto() {
		DadosEntradaCalculo entrada = new DadosEntradaCalculo(
				TipoEdificacao.COMERCIAL,
				2,
				new BigDecimal("100.00"),
				false,
				List.of(),
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				List.of(),
				BigDecimal.ZERO,
				List.of(
						new CondicionadorArEntrada(new BigDecimal("9000"), UnidadePotenciaAr.BTU_H, 10),
						new CondicionadorArEntrada(new BigDecimal("2.50"), UnidadePotenciaAr.KVA, 5)),
				List.of(),
				false);

		ResultadoCalculo resultado = calculadora.calcular(entrada);

		// 10 * 1.55 + 5 * 2.50 = 15.50 + 12.50 = 28.00; total 15 aparelhos -> Tabela 12 comercial = 0.90 -> 25.20
		assertEquals(0, new BigDecimal("25.20").compareTo(resultado.far()));
		assertEquals(0, new BigDecimal("25.20").compareTo(resultado.dc()));
	}

	@Test
	@DisplayName("FAR falha com CoberturaNormativaException quando capacidade em BTU/h não consta na Tabela 11")
	void rejeitaBtuForaDaTabela11() {
		DadosEntradaCalculo entrada = new DadosEntradaCalculo(
				TipoEdificacao.COMERCIAL,
				1,
				new BigDecimal("10.00"),
				false,
				List.of(),
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				List.of(),
				BigDecimal.ZERO,
				List.of(new CondicionadorArEntrada(new BigDecimal("8000"), UnidadePotenciaAr.BTU_H, 2)),
				List.of(),
				false);

		CoberturaNormativaException erro = assertThrows(CoberturaNormativaException.class,
				() -> calculadora.calcular(entrada));
		assertTrue(erro.getMessage().contains("Tabela 11"));
		assertTrue(erro.getMessage().contains("8000"));
	}

	@Test
	@DisplayName("DVE calcula estação conectada em medidor individual de apartamento aplicando Quadro 33 (Anexo I item 13)")
	void calcularDveComMedidorIndividualApartamento() {
		DadosEntradaCalculo entrada = new DadosEntradaCalculo(
				TipoEdificacao.RESIDENCIAL,
				20,
				new BigDecimal("150.00"),
				false,
				List.of(new ApartamentoEntrada(new BigDecimal("80"), 20)),
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				List.of(),
				BigDecimal.ZERO,
				List.of(),
				List.of(new EstacaoRecargaEntrada(new BigDecimal("7.4"), 12,
						TipoConexaoRecarga.MEDIDOR_INDIVIDUAL_APARTAMENTO)),
				false);

		ResultadoCalculo resultado = calculadora.calcular(entrada);

		// 12 estacoes -> Quadro 33 faixa 11 a 20 -> fator 0.86; 12 * 7.4 * 0.86 = 76.368
		assertEquals(0, new BigDecimal("76.368").compareTo(resultado.dve()));
		PassoCalculo passoDve = resultado.memoria().passos().stream()
				.filter(p -> "DVE".equals(p.idRegra()))
				.findFirst()
				.orElseThrow();
		assertTrue(passoDve.condicao().contains("medidor individual"));
	}

	@Test
	@DisplayName("DVE soma estações de medidor individual e quadro exclusivo na mesma faixa do Quadro 33")
	void calcularDveComConexoesMistas() {
		DadosEntradaCalculo entrada = new DadosEntradaCalculo(
				TipoEdificacao.MISTO,
				25,
				new BigDecimal("250.00"),
				false,
				List.of(new ApartamentoEntrada(new BigDecimal("70"), 20)),
				new BigDecimal("2000"),
				new BigDecimal("1000"),
				List.of(),
				new BigDecimal("15"),
				List.of(new CondicionadorArEntrada(new BigDecimal("18000"), UnidadePotenciaAr.BTU_H, 4)),
				List.of(
						new EstacaoRecargaEntrada(new BigDecimal("7.0"), 10,
								TipoConexaoRecarga.MEDIDOR_INDIVIDUAL_APARTAMENTO),
						new EstacaoRecargaEntrada(new BigDecimal("22.0"), 2,
								TipoConexaoRecarga.QUADRO_EXCLUSIVO_CONDOMINIO)),
				false);

		ResultadoCalculo resultado = calculadora.calcular(entrada);

		// AC: 4 * 2.86 * 1.00 = 11.44 kVA
		// VE: (10 * 7.0 + 2 * 22.0) = 114.0; total 12 estacoes -> 0.86 -> 98.04 kVA
		assertEquals(0, new BigDecimal("11.44").compareTo(resultado.far()));
		assertEquals(0, new BigDecimal("98.04").compareTo(resultado.dve()));
	}

}
