package tech.thatgravyboat.hyconfig;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Constants;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.singleplayer.SingleplayerModule;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import tech.thatgravyboat.hyconfig.pages.ConfigsPage;

import javax.annotation.Nonnull;

public class HyConfigCommand extends AbstractPlayerCommand {

    private static final Message MESSAGE_SINGLEPLAYER_OWNER_REQ = Message.translation("hyconfig.command.singleplayerOwnerReq");
    private static final Message MESSAGE_MISSING_PERMISSION = Message.translation("hyconfig.command.missingPermission");
    private static final Message MESSAGE_NO_ACTION = Message.translation("hyconfig.command.modify.noAction");
    private static final String MESSAGE_ADDED = "hyconfig.command.add.message";
    private static final String MESSAGE_REMOVED = "hyconfig.command.remove.message";

    private static final String EDITOR_GROUP = "HyConfigEditor";
    private static final String ADMIN_GROUP = "HyConfigAdmin";

    public HyConfigCommand() {
        super("hyconfig", "hyconfig.command.description");

        this.addSubCommand(new Modify(true));
        this.addSubCommand(new Modify(false));
    }

    @Override
    protected boolean canGeneratePermission() {
        return false;
    }

    @Override
    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        var player = context.senderAs(Player.class);

        var hasPermission = PermissionsModule.get().getGroupsForUser(playerRef.getUuid()).contains(EDITOR_GROUP);
        var isSingleplayer = Constants.SINGLEPLAYER;
        var isOwner = isSingleplayer && SingleplayerModule.isOwner(playerRef);

        if (!hasPermission && !isOwner) {
            if (isSingleplayer) {
                player.sendMessage(MESSAGE_SINGLEPLAYER_OWNER_REQ);
            } else {
                player.sendMessage(MESSAGE_MISSING_PERMISSION);
            }
        } else {
            player.getPageManager().openCustomPage(ref, store, new ConfigsPage(playerRef));
        }
    }

    public static class Modify extends AbstractPlayerCommand {

        private final boolean add;
        private final RequiredArg<PlayerRef> arg;

        public Modify(boolean add) {
            super(add ? "add" : "remove", "Modify a user in the HyConfigEditor group");
            this.add = add;

            this.arg = this.withRequiredArg("player", "The player you want to modify", ArgTypes.PLAYER_REF);
        }

        @Override
        protected boolean canGeneratePermission() {
            return false;
        }

        @Override
        protected void execute(@Nonnull CommandContext commandContext, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            var player = commandContext.senderAs(Player.class);
            var target = commandContext.get(this.arg);
            var hasPermission = PermissionsModule.get().getGroupsForUser(playerRef.getUuid()).contains(ADMIN_GROUP);
            var groupMembers = PermissionsModule.get().getGroupsForUser(target.getUuid());

            if (!hasPermission && (!Constants.SINGLEPLAYER || !SingleplayerModule.isOwner(playerRef))) {
                player.sendMessage(MESSAGE_MISSING_PERMISSION);
            } else if (this.add && !groupMembers.contains(EDITOR_GROUP)) {
                PermissionsModule.get().addUserToGroup(target.getUuid(), EDITOR_GROUP);
                player.sendMessage(Message.translation(MESSAGE_ADDED).param("username", target.getUsername()));
            } else if (!this.add && groupMembers.contains(EDITOR_GROUP)) {
                PermissionsModule.get().removeUserFromGroup(target.getUuid(), EDITOR_GROUP);
                player.sendMessage(Message.translation(MESSAGE_REMOVED).param("username", target.getUsername()));
            } else {
                player.sendMessage(MESSAGE_NO_ACTION);
            }
        }
    }
}
