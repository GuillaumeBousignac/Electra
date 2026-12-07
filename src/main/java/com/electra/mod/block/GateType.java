package com.electra.mod.block;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

/**
 * Composants logiques au FE. Toutes les faces sont relatives à la sortie (FACING) :
 *
 *            sortie (avant)
 *                 ▲
 *   entrée A ◄─ [porte] ─► entrée B        (gauche / droite)
 *                 ▼
 *          alimentation (arrière)
 *
 * - AND / OR / XOR : l'énergie de sortie est puisée dans les entrées ; pas d'alimentation à l'arrière.
 * - NOT : une seule entrée (A), qui ne sert que de signal ; l'énergie vient de l'arrière.
 * - NAND / NOR / XNOR : les entrées ne servent que de signal ; l'énergie vient de l'arrière
 *   (la sortie peut être active alors qu'aucune entrée ne l'est).
 * - LATCH (bascule SR) : A arme la sortie, B la coupe (B l'emporte) ; la sortie garde son état.
 * - COUNTER (compteur) : compte les impulsions de A, B remet à zéro ; la sortie s'active quand le
 *   seuil est atteint. Clic droit : change le seuil.
 * - TIMER (temporisateur) : une seule entrée (A) ; la sortie reproduit A avec un retard réglable
 *   (clic droit, même réglage que l'horloge : LogicGateBlock#DELAY).
 * - SWITCH (interrupteur) : pas d'entrées ; laisse passer le courant de l'arrière vers l'avant
 *   quand il est enclenché (clic droit).
 * - CLOCK (horloge) : pas d'entrées ; coupe et rétablit le courant de l'arrière vers l'avant en boucle.
 *   Clic droit : durée de chaque phase (4 réglages, comme un répéteur, voir LogicGateBlock#DELAY).
 */
public enum GateType implements StringRepresentable {
    //   identifiant      entrée A  entrée B  alimentation arrière
    AND("and_gate",       true,     true,     false),
    OR("or_gate",         true,     true,     false),
    NOT("not_gate",       true,     false,    true),
    NAND("nand_gate",     true,     true,     true),
    NOR("nor_gate",       true,     true,     true),
    XOR("xor_gate",       true,     true,     false),
    XNOR("xnor_gate",     true,     true,     true),
    LATCH("sr_latch",     true,     true,     true),
    COUNTER("counter",    true,     true,     true),
    TIMER("delay_timer",  true,     false,    true),
    SWITCH("energy_switch", false,  false,    true),
    CLOCK("energy_clock", false,    false,    true);

    public static final Codec<GateType> CODEC = StringRepresentable.fromEnum(GateType::values);

    private final String id;
    private final boolean hasInputA;
    private final boolean hasInputB;
    private final boolean hasPowerSide;

    GateType(String id, boolean hasInputA, boolean hasInputB, boolean hasPowerSide) {
        this.id = id;
        this.hasInputA = hasInputA;
        this.hasInputB = hasInputB;
        this.hasPowerSide = hasPowerSide;
    }

    /** Identifiant du bloc (and_gate, or_gate, not_gate, energy_switch, energy_clock, etc.). */
    public String id()               { return id; }
    /** Face gauche raccordable (entrée A). */
    public boolean hasInputs()       { return hasInputA; }
    /** Face droite raccordable (entrée B). */
    public boolean hasInputB()       { return hasInputB; }
    /** Face arrière raccordable (alimentation). */
    public boolean hasPowerSide()    { return hasPowerSide; }
    /** Les entrées fournissent aussi l'énergie de sortie (AND / OR / XOR). */
    public boolean inputsCarryPower() { return hasInputA && !hasPowerSide; }

    /**
     * Résultat logique des portes sans mémoire. Interrupteur : {@code a} = enclenché ;
     * horloge : {@code a} = phase active. Bascule, compteur et temporisateur ont un état
     * interne : leur résultat est calculé par l'entité de bloc.
     */
    public boolean evaluate(boolean a, boolean b) {
        return switch (this) {
            case AND -> a && b;
            case OR -> a || b;
            case NOT -> !a;
            case NAND -> !(a && b);
            case NOR -> !(a || b);
            case XOR -> a ^ b;
            case XNOR -> a == b;
            case SWITCH, CLOCK, LATCH, COUNTER, TIMER -> a;
        };
    }

    @Override
    public @NotNull String getSerializedName() {
        return id;
    }
}
