package com.neoenergia.neodemanda.motor.norma;

import java.math.BigDecimal;
import java.util.Arrays;

import com.neoenergia.neodemanda.motor.saida.ReferenciaNormativa;

/**
 * Fatores de demanda para condicionadores de ar conforme Tabela 12 da DIS-NOR-030 Rev. 07.
 */
public enum Tabela12FatorDemandaAr {

	DE_1_A_10("1 a 10", 1, 10, "1.00", "1.00"),
	DE_11_A_20("11 a 20", 11, 20, "0.90", "0.86"),
	DE_21_A_30("21 a 30", 21, 30, "0.82", "0.80"),
	DE_31_A_40("31 a 40", 31, 40, "0.80", "0.78"),
	DE_41_A_50("41 a 50", 41, 50, "0.77", "0.75"),
	DE_51_A_75("51 a 75", 51, 75, "0.75", "0.70"),
	DE_76_A_100("76 a 100", 76, 100, "0.75", "0.65"),
	ACIMA_DE_100("acima de 100", 101, null, "0.75", "0.60");

	private final String faixa;

	private final int minAparelhos;

	private final Integer maxAparelhos;

	private final BigDecimal fatorComercial;

	private final BigDecimal fatorResidencial;

	Tabela12FatorDemandaAr(String faixa, int minAparelhos, Integer maxAparelhos, String fatorComercial,
			String fatorResidencial) {
		this.faixa = faixa;
		this.minAparelhos = minAparelhos;
		this.maxAparelhos = maxAparelhos;
		this.fatorComercial = new BigDecimal(fatorComercial);
		this.fatorResidencial = new BigDecimal(fatorResidencial);
	}

	public static ReferenciaNormativa referencia() {
		return ReferenciaTermo.TABELA_12.referencia();
	}

	public static Tabela12FatorDemandaAr porQuantidade(int quantidadeAparelhos) {
		return Arrays.stream(values())
				.filter(item -> contem(item, quantidadeAparelhos))
				.findFirst()
				.orElseThrow(() -> SuporteNormas.semCobertura(referencia(), "fator para " + quantidadeAparelhos + " aparelho(s)"));
	}

	private static boolean contem(Tabela12FatorDemandaAr item, int quantidadeAparelhos) {
		return quantidadeAparelhos >= item.minAparelhos
				&& (item.maxAparelhos == null || quantidadeAparelhos <= item.maxAparelhos);
	}

	public String faixa() {
		return faixa;
	}

	public BigDecimal fatorComercial() {
		return fatorComercial;
	}

	public BigDecimal fatorResidencial() {
		return fatorResidencial;
	}

}
