package com.kuronami.ricetomeetyou.serving;

/**
 * 自分の天板ブロックの目印。
 *
 * <p>{@link TableSurface#TABLE_SURFACES} に入っている自分の天板は、右クリックを器へ渡す順番を
 * ブロック自身が決めている（調理台は包丁やまな板の作業が先）。他MODの机と同じ共通の振り分けで
 * 先に器へ渡すと、その順番を飛ばしてしまうので、共通の振り分けはこの目印のブロックを扱わない。
 */
public interface TableSurfaceBlock {
}
