package com.neoenergia.neodemanda.motor.norma;

import java.math.BigDecimal;
import java.util.Arrays;

import com.neoenergia.neodemanda.motor.saida.ReferenciaNormativa;

/**
 * Potências de referência (kVA) para condicionadores de ar conforme Tabela 11 da DIS-NOR-030 Rev. 07.
 */
public enum Tabela11CondicionadoresAr {

	BTU_7500("7500", "1.10"),
	BTU_9000("9000", "1.55"),
	BTU_10000("10000", "1.65"),
	BTU_12000("12000", "1.90"),
	BTU_15000("15000", "2.10"),
	BTU_18000("18000", "2.86"),
	BTU_21000("21000", "3.08"),
	BTU_30000("30000", "4.00"),
	BTU_41000("41000", "5.50"),
	BTU_60000("60000", "9.00");

	private final BigDecimal btuH;

	private final BigDecimal potenciaKva;

	Tabela11CondicionadoresAr(String btuH, String potenciaKva) {
		this.btuH = new BigDecimal(btuH);
		this.potenciaKva = new BigDecimal(potenciaKva);
	}

	public static ReferenciaNormativa referencia() {
		return ReferenciaTermo.TABELA_11.referencia();
	}

	public static Tabela11CondicionadoresAr porBtuH(BigDecimal btuH) {
		return Arrays.stream(values())
				.filter(item -> btuH.compareTo(item.btuH) == 0)
				.findFirst()
				.orElseThrow(() -> SuporteNormas.semCobertura(referencia(), "potência para " + SuporteNormas.texto(btuH) + " BTU/h"));
	}

	public BigDecimal btuH() {
		return btuH;
	}

	public BigDecimal potenciaKva() {
		return potenciaKva;
	}

}
