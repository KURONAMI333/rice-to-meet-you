package com.kuronami.ricetomeetyou.prep;

import java.util.List;

/**
 * 調理台の操作表。手の中身 × しゃがみ × 当たった所 の全部を、この1つの表だけ決める。
 * 表に無い組み合わせは {@link Action#NONE}。
 */
public final class PrepTableActions {

    public enum Held {
        DISH, MATERIAL, TOOL, EMPTY, LIVE_BUCKET, EMPTY_BUCKET, OTHER_BUCKET
    }

    public enum Hit {
        EMPTY, MATERIAL, SECOND, TOOL, VESSEL
    }

    public enum Action {
        NONE,
        PLACE_MATERIAL,
        START_WORK,
        START_GRIP,
        PLACE_TOOL,
        TAKE_TOOL,
        TAKE_MATERIAL,
        PLACE_ON_VESSEL,
        EAT_HELD,
        VESSEL_INTERACT,
        TAKE_FROM_VESSEL,
        PLACE_LIVE_FISH,
        TAKE_LIVE_FISH
    }

    public record Row(Held held, boolean sneaking, Hit hit, Action action) {
    }

    private static final List<Row> ROWS = List.of(
            // 素手
            new Row(Held.EMPTY, false, Hit.EMPTY, Action.NONE),
            new Row(Held.EMPTY, false, Hit.MATERIAL, Action.START_WORK),
            new Row(Held.EMPTY, false, Hit.SECOND, Action.START_GRIP),
            new Row(Held.EMPTY, true, Hit.SECOND, Action.TAKE_MATERIAL),
            new Row(Held.EMPTY, false, Hit.TOOL, Action.TAKE_TOOL),
            new Row(Held.EMPTY, false, Hit.VESSEL, Action.VESSEL_INTERACT),
            new Row(Held.EMPTY, true, Hit.EMPTY, Action.NONE),
            new Row(Held.EMPTY, true, Hit.MATERIAL, Action.TAKE_MATERIAL),
            new Row(Held.EMPTY, true, Hit.TOOL, Action.TAKE_TOOL),
            new Row(Held.EMPTY, true, Hit.VESSEL, Action.TAKE_FROM_VESSEL),
            // 材料を持つ
            new Row(Held.MATERIAL, false, Hit.EMPTY, Action.PLACE_MATERIAL),
            new Row(Held.MATERIAL, false, Hit.MATERIAL, Action.START_WORK),
            new Row(Held.MATERIAL, false, Hit.SECOND, Action.PLACE_MATERIAL),
            new Row(Held.MATERIAL, true, Hit.SECOND, Action.PLACE_MATERIAL),
            new Row(Held.MATERIAL, false, Hit.TOOL, Action.START_WORK),
            new Row(Held.MATERIAL, false, Hit.VESSEL, Action.NONE),
            new Row(Held.MATERIAL, true, Hit.EMPTY, Action.PLACE_MATERIAL),
            new Row(Held.MATERIAL, true, Hit.MATERIAL, Action.PLACE_MATERIAL),
            new Row(Held.MATERIAL, true, Hit.TOOL, Action.PLACE_MATERIAL),
            new Row(Held.MATERIAL, true, Hit.VESSEL, Action.NONE),
            // 道具を持つ（包丁はタグで受ける）
            new Row(Held.TOOL, false, Hit.EMPTY, Action.PLACE_TOOL),
            new Row(Held.TOOL, false, Hit.MATERIAL, Action.START_WORK),
            new Row(Held.TOOL, false, Hit.SECOND, Action.NONE),
            new Row(Held.TOOL, true, Hit.SECOND, Action.PLACE_TOOL),
            new Row(Held.TOOL, false, Hit.TOOL, Action.NONE),
            new Row(Held.TOOL, false, Hit.VESSEL, Action.NONE),
            new Row(Held.TOOL, true, Hit.EMPTY, Action.PLACE_TOOL),
            new Row(Held.TOOL, true, Hit.MATERIAL, Action.PLACE_TOOL),
            new Row(Held.TOOL, true, Hit.TOOL, Action.PLACE_TOOL),
            new Row(Held.TOOL, true, Hit.VESSEL, Action.NONE),
            // 出来上がった料理を持つ
            new Row(Held.DISH, false, Hit.EMPTY, Action.EAT_HELD),
            new Row(Held.DISH, false, Hit.MATERIAL, Action.NONE),
            new Row(Held.DISH, false, Hit.SECOND, Action.NONE),
            new Row(Held.DISH, true, Hit.SECOND, Action.NONE),
            new Row(Held.DISH, false, Hit.TOOL, Action.NONE),
            new Row(Held.DISH, false, Hit.VESSEL, Action.PLACE_ON_VESSEL),
            new Row(Held.DISH, true, Hit.EMPTY, Action.NONE),
            new Row(Held.DISH, true, Hit.MATERIAL, Action.NONE),
            new Row(Held.DISH, true, Hit.TOOL, Action.NONE),
            new Row(Held.DISH, true, Hit.VESSEL, Action.NONE),
            // 生きた魚のバケツを持つ（置ける位置は PLACE_MATERIAL と同じ）
            new Row(Held.LIVE_BUCKET, false, Hit.EMPTY, Action.PLACE_LIVE_FISH),
            new Row(Held.LIVE_BUCKET, false, Hit.MATERIAL, Action.NONE),
            new Row(Held.LIVE_BUCKET, false, Hit.SECOND, Action.PLACE_LIVE_FISH),
            new Row(Held.LIVE_BUCKET, false, Hit.TOOL, Action.NONE),
            new Row(Held.LIVE_BUCKET, false, Hit.VESSEL, Action.NONE),
            new Row(Held.LIVE_BUCKET, true, Hit.EMPTY, Action.PLACE_LIVE_FISH),
            new Row(Held.LIVE_BUCKET, true, Hit.MATERIAL, Action.PLACE_LIVE_FISH),
            new Row(Held.LIVE_BUCKET, true, Hit.SECOND, Action.PLACE_LIVE_FISH),
            new Row(Held.LIVE_BUCKET, true, Hit.TOOL, Action.PLACE_LIVE_FISH),
            new Row(Held.LIVE_BUCKET, true, Hit.VESSEL, Action.NONE),
            // 空のバケツを持つ（生きた魚をバケツに戻す）
            new Row(Held.EMPTY_BUCKET, false, Hit.EMPTY, Action.NONE),
            new Row(Held.EMPTY_BUCKET, false, Hit.MATERIAL, Action.NONE),
            new Row(Held.EMPTY_BUCKET, false, Hit.SECOND, Action.NONE),
            new Row(Held.EMPTY_BUCKET, false, Hit.TOOL, Action.NONE),
            new Row(Held.EMPTY_BUCKET, false, Hit.VESSEL, Action.NONE),
            new Row(Held.EMPTY_BUCKET, true, Hit.EMPTY, Action.NONE),
            new Row(Held.EMPTY_BUCKET, true, Hit.MATERIAL, Action.TAKE_LIVE_FISH),
            new Row(Held.EMPTY_BUCKET, true, Hit.SECOND, Action.NONE),
            new Row(Held.EMPTY_BUCKET, true, Hit.TOOL, Action.NONE),
            new Row(Held.EMPTY_BUCKET, true, Hit.VESSEL, Action.NONE),
            // 締められないバケツ
            new Row(Held.OTHER_BUCKET, false, Hit.EMPTY, Action.NONE),
            new Row(Held.OTHER_BUCKET, false, Hit.MATERIAL, Action.NONE),
            new Row(Held.OTHER_BUCKET, false, Hit.SECOND, Action.NONE),
            new Row(Held.OTHER_BUCKET, false, Hit.TOOL, Action.NONE),
            new Row(Held.OTHER_BUCKET, false, Hit.VESSEL, Action.NONE),
            new Row(Held.OTHER_BUCKET, true, Hit.EMPTY, Action.NONE),
            new Row(Held.OTHER_BUCKET, true, Hit.MATERIAL, Action.NONE),
            new Row(Held.OTHER_BUCKET, true, Hit.SECOND, Action.NONE),
            new Row(Held.OTHER_BUCKET, true, Hit.TOOL, Action.NONE),
            new Row(Held.OTHER_BUCKET, true, Hit.VESSEL, Action.NONE));

    private PrepTableActions() {
    }

    public static List<Row> rows() {
        return ROWS;
    }

    public static Action actionFor(Held held, boolean sneaking, Hit hit) {
        for (Row row : ROWS) {
            if (row.held() == held && row.sneaking() == sneaking && row.hit() == hit) {
                return row.action();
            }
        }
        return Action.NONE;
    }
}
