    .data
input_port:      .word  0x80
output_port:     .word  0x84
invalid_value:   .word  -1
overflow_value:  .word  0xCCCCCCCC
stack_top:       .word  0x1000

    .text
    .org 0x88
_start:
    addi t0, zero, input_port      /                                /                /
                                   /                                / lw s0fp, 0(t0) /
    addi t0, zero, output_port     /                                /                /
                                   /                                / lw s1, 0(t0)   /
    addi t0, zero, stack_top       /                                /                /
                                   /                                / lw sp, 0(t0)   /
    addi s4, sp, -4                /                                /                /
    addi t1, zero, 31              /                                /                /                             ; shift amount
                                   /                                / lw s2, 0(s0fp) /                             ; s2 = amount of groups
                                   /                                /                / blt s2, zero, invalid_input
    add s9, s2, s2                 /                                /                /                             ; s9 = amount of groups * 2
    add s9, s9, s9                 /                                /                /                             ; s9 = amount of groups * 4
                                   /                                /                / beqz s2, output_start

group_loop:
                                   /                                / lw a0, 0(s0fp) /
                                   /                                / lw a1, 0(s0fp) /
                                   /                                / lw a2, 0(s0fp) /
                                   /                                / lw a3, 0(s0fp) /
                                   /                                / lw a4, 0(s0fp) /
                                   /                                / lw a5, 0(s0fp) /
                                   /                                / lw a6, 0(s0fp) /
                                   /                                / lw a7, 0(s0fp) /
                                   /                                /                / jal ra, mac_group
    addi s2, s2, -1                /                                /                / bnez s2, group_loop

output_start:
                                   /                                /                / beqz s9, finish
output_loop:
                                   /                                / lw t0, 0(s4)   /
                                   /                                / sw t0, 0(s1)   /
    addi s4, s4, -4                /                                /                /
    addi s9, s9, -1                /                                /                / bnez s9, output_loop
                                   /                                /                / j finish

invalid_input:
    addi t0, zero, invalid_value   /                                /                /
                                   /                                / lw t0, 0(t0)   /
                                   /                                / sw t0, 0(s1)   /
                                   /                                /                / j finish

overflow:
    addi t0, zero, overflow_value  /                                /                /
                                   /                                / lw t0, 0(t0)   /
                                   /                                / sw t0, 0(s1)   /

finish:
                                   /                                /                / halt

mac_group:
    mul t2, a0, a4                 / mulh s5, a0, a4                /                /
    mul t3, a1, a5                 / mulh s6, a1, a5                /                /
    mul t4, a2, a6                 / mulh s7, a2, a6                /                /
    mul t5, a3, a7                 / mulh s8, a3, a7                /                /

    sra t0, t2, t1                 /                                /                / bne s5, t0, overflow
    sra t0, t3, t1                 /                                /                / bne s6, t0, overflow
    sra t0, t4, t1                 /                                /                / bne s7, t0, overflow
    sra t0, t5, t1                 /                                /                / bne s8, t0, overflow

    addi sp, sp, -4                /                                /                /
                                   /                                / sw t2, 0(sp)   /
    addi sp, sp, -4                /                                /                /
                                   /                                / sw t3, 0(sp)   /
    addi sp, sp, -4                /                                /                /
                                   /                                / sw t4, 0(sp)   /
    addi sp, sp, -4                /                                /                /
                                   /                                / sw t5, 0(sp)   /
                                   /                                /                / jalr zero, ra, 0
