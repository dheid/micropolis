package micropolisj.gameplay.move;

/**
 * One thing a player did to a city, which changed its simulation or the numbers its chance draws.
 * Choosing goals changes neither, so it is no move. Changed balancing values cannot be replayed and
 * close the log instead ({@link CloseReason#UNKNOWN_CHANGE}).
 */
public sealed interface PlayerMove
    permits ToolMove,
        UndoMove,
        RedoMove,
        OptionsMove,
        RatesMove,
        LoanMove,
        DisasterMove,
        KeywordMove,
        CaptureMove,
        DisasterCaptureMove,
        ReloadMove {}
