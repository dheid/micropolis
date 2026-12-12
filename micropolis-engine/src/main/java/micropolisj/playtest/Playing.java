package micropolisj.playtest;

/** Those who carry out the commands of a session. */
record Playing(
    SessionCommands session,
    PlayCommands play,
    OptionCommands options,
    ViewCommands view,
    Pictures pictures) {}
