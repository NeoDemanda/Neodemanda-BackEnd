package com.neoenergia.neodemanda.motor.regra;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.neoenergia.neodemanda.motor.contexto.ChaveResultado;
import com.neoenergia.neodemanda.motor.contexto.ContextoCalculo;
import com.neoenergia.neodemanda.motor.entrada.CondicionadorArEntrada;
import com.neoenergia.neodemanda.motor.entrada.UnidadePotenciaAr;
import com.neoenergia.neodemanda.motor.norma.ReferenciaTermo;
import com.neoenergia.neodemanda.motor.norma.Tabela11CondicionadoresAr;
import com.neoenergia.neodemanda.motor.norma.Tabela12FatorDemandaAr;
import com.neoenergia.neodemanda.motor.saida.PassoCalculo;
import com.neoenergia.neodemanda.motor.saida.UnidadeMedida;

final class RegraFar extends RegraDemanda {

	private static final String FORMULA = "far = ∑ PAC × Fd_AC";

	RegraFar() {
		super("FAR", "Demanda de ar-condicionado comercial", "far", ReferenciaTermo.FAR.referencia());
	}

	@Override
	public void aplicar(ContextoCalculo contexto) {
		List<CondicionadorArEntrada> condicionadores = contexto.entrada().condicionadoresAr();
		if (condicionadores.isEmpty()) {
			contexto.registrar(ChaveResultado.FAR, BigDecimal.ZERO);
			contexto.memoria().adicionar(passo(contexto, FORMULA, "far = 0", BigDecimal.ZERO, UnidadeMedida.KVA)
					.condicao("Sem condicionadores de ar")
					.entrada("Quantidade de condicionadores", BigDecimal.ZERO, UnidadeMedida.ADIMENSIONAL)
					.referenciaNormativa(ReferenciaTermo.FAR.referencia())
					.build());
			return;
		}

		int totalAparelhos = condicionadores.stream().mapToInt(CondicionadorArEntrada::quantidade).sum();
		Tabela12FatorDemandaAr faixa = Tabela12FatorDemandaAr.porQuantidade(totalAparelhos);
		BigDecimal fator = faixa.fatorComercial();
		BigDecimal somaPac = BigDecimal.ZERO;
		List<String> termos = new ArrayList<>();
		List<String> detalhes = new ArrayList<>();
		boolean usouTabela11 = false;

		for (CondicionadorArEntrada item : condicionadores) {
			BigDecimal pac = potenciaUnitariaKva(item);
			if (item.unidadePotencia() == UnidadePotenciaAr.BTU_H) {
				usouTabela11 = true;
				detalhes.add(FormatoMemorial.numero(item.potencia()) + " BTU/h → Tabela 11: "
						+ FormatoMemorial.numero(pac) + " kVA");
			}
			else {
				detalhes.add(FormatoMemorial.numero(pac) + " kVA");
			}
			somaPac = somaPac.add(pac.multiply(quantidade(item.quantidade())));
			termos.add(FormatoMemorial.numero(pac) + " × " + item.quantidade());
		}

		BigDecimal far = somaPac.multiply(fator);
		contexto.registrar(ChaveResultado.FAR, far);

		String condicao = totalAparelhos + " aparelho(s) → Tabela 12 (comercial), faixa " + faixa.faixa()
				+ ": " + FormatoMemorial.numero(fator) + " (" + String.join("; ", detalhes) + ")";
		PassoCalculo.Builder builder = passo(contexto, FORMULA,
				"far = (" + String.join(" + ", termos) + ") × " + FormatoMemorial.numero(fator), far, UnidadeMedida.KVA)
				.condicao(condicao)
				.entrada("Quantidade de condicionadores", BigDecimal.valueOf(totalAparelhos), UnidadeMedida.ADIMENSIONAL)
				.entrada("∑ PAC", somaPac, UnidadeMedida.KVA)
				.entrada("Fd_AC", fator, UnidadeMedida.ADIMENSIONAL)
				.referenciaNormativa(ReferenciaTermo.FAR.referencia())
				.referenciaNormativa(Tabela12FatorDemandaAr.referencia());
		if (usouTabela11) {
			builder.referenciaNormativa(Tabela11CondicionadoresAr.referencia());
		}
		contexto.memoria().adicionar(builder.build());
	}

	private static BigDecimal potenciaUnitariaKva(CondicionadorArEntrada item) {
		return switch (item.unidadePotencia()) {
			case BTU_H -> Tabela11CondicionadoresAr.porBtuH(item.potencia()).potenciaKva();
			case KVA -> item.potencia();
		};
	}

}
