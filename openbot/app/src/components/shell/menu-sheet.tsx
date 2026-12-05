import {
  IconArchive,
  IconChevronRight,
  IconMessagePlus,
  IconTrash,
} from "@tabler/icons-react";
import { useMutation, useQuery } from "@tanstack/react-query";
import { Link, type LinkOptions, useNavigate } from "@tanstack/react-router";
import { type ReactNode, useId, useRef, useState } from "react";
import { DuetIcon, type DuetIconName } from "@/components/duet/icons";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetTitle,
} from "@/components/ui/sheet";
import { useOnScreen } from "@/hooks/use-on-screen";
import {
  conversationTitle,
  firstMessageQueryOptions,
} from "@/lib/channels/conversation-title";
import { deleteChannelMutationOptions } from "@/lib/channels/mutations";
import {
  archiveDuetChannelMutationOptions,
} from "@/lib/duet-channels/mutations";
import type { DuetChannel } from "@/lib/duet-channels/queries";
import { useDuetChannels } from "@/lib/duet-channels/use-channel";
import { cn } from "@/lib/utils";
import { queryClient } from "@/query-client";

type Page = {
  label: string;
  to: LinkOptions["to"];
  icon: DuetIconName;
  badge?: ReactNode;
};

/** Configuration pages kept folded under Manage at the foot of the drawer. */
const MANAGE_PAGES: Page[] = [
  { label: "Connections", to: "/connections", icon: "plug" },
  { label: "Capabilities", to: "/capabilities", icon: "box" },
  { label: "Routines", to: "/routines", icon: "repeat" },
  { label: "Approval rules", to: "/settings/approvals", icon: "shieldCheck" },
];

/** Whether Manage was left open, kept in this browser between visits. */
export const MANAGE_STORAGE_KEY = "openbot.menu-manage";
/** Whether Archived was left open, kept the same way. */
export const ARCHIVED_STORAGE_KEY = "openduet.menu-archived";

/** Everything's line under its name. */
export const EVERYTHING_LINE = "All chat context across every channel";

/**
 * Only the exact stored `open` starts a group open. A key never written, or storage this browser will
 * not give us, leaves it closed, which is where it starts for everybody.
 */
function rememberedOpen(key: string): boolean {
  try {
    return window.localStorage.getItem(key) === "open";
  } catch {
    return false;
  }
}

function rememberOpen(key: string, open: boolean): void {
  try {
    window.localStorage.setItem(key, open ? "open" : "closed");
  } catch {
    // Storage can be unavailable or full. The group still opens; it just starts closed next time.
  }
}

/** A group in the menu that opens and closes, and remembers which it was in this browser. */
function useRememberedGroup(key: string) {
  const [open, setOpen] = useState(() => rememberedOpen(key));
  const id = useId();
  return {
    open,
    id,
    toggle: () => {
      rememberOpen(key, !open);
      setOpen(!open);
    },
  };
}

/** A row in the menu: a line glyph and the place's name at the drawer's size. */
const ROW =
  "type-nav flex min-h-12 w-full items-center gap-3 rounded-[22px] px-3 font-medium text-duet-ink transition-colors duration-[var(--duet-dur-tap)] hover:bg-duet-tile active:bg-duet-tile focus-visible:outline-none focus-visible:ring-3 focus-visible:ring-duet-accent/40 [&_svg]:shrink-0 [&_svg]:text-duet-ink-2";

/** The glyph at the head of a menu row. */
function RowIcon({ name }: { name: DuetIconName }) {
  return <DuetIcon name={name} size={22} />;
}

/**
 * Chat-first drawer behind the top-left menu button:
 * `+ New chat` at the top, followed by scrollable Chat history (every conversation newest-first
 * with instant access and delete), then `Manage` (Connections, Capabilities, Routines, Approval rules)
 * and `Settings` anchored at the bottom.
 */
export function MenuSheet({
  open,
  onOpenChange,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  /** Retained in props signature for backwards compatibility with AppShell. */
  onNewChannel?: () => void;
}) {
  const navigate = useNavigate();
  const manage = useRememberedGroup(MANAGE_STORAGE_KEY);
  const archived = useRememberedGroup(ARCHIVED_STORAGE_KEY);
  const { bot, list } = useDuetChannels();
  const unarchive = useMutation(archiveDuetChannelMutationOptions(queryClient));
  const deleteChannel = useMutation(deleteChannelMutationOptions(queryClient));
  const close = () => onOpenChange(false);

  const everythingId = list.data?.everythingId ?? null;
  const allChannels = list.data?.channels ?? [];

  // Show all active/unarchived conversations in chat history sorted newest activity first.
  const history = [...allChannels]
    .filter(
      (channel) =>
        channel.archivedAt === null &&
        (channel.id === everythingId ||
          channel.lastMessageAt !== null ||
          channel.dressed),
    )
    .sort((a, b) =>
      (b.lastMessageAt ?? b.createdAt).localeCompare(
        a.lastMessageAt ?? a.createdAt,
      ),
    );

  // Archived items (only shown when non-empty).
  const away = [...allChannels]
    .filter((channel) => channel.archivedAt !== null)
    .sort((a, b) => (b.archivedAt ?? "").localeCompare(a.archivedAt ?? ""));

  const handleNewChat = () => {
    close();
    void navigate({
      to: "/channel/new",
      search: bot?.id ? { agent: bot.id } : {},
    });
  };

  return (
    <Sheet onOpenChange={onOpenChange} open={open}>
      <SheetContent
        className="duet-face w-[320px] gap-0 bg-duet-surface p-0 sm:max-w-[340px]"
        showCloseButton={false}
        side="left"
      >
        <SheetTitle className="sr-only">Menu</SheetTitle>
        <SheetDescription className="sr-only">
          Start a new chat, browse chat history, and open settings
        </SheetDescription>

        <nav
          aria-label="Menu"
          className="flex min-h-0 flex-1 flex-col px-3 pt-5 pb-4"
        >
          <button
            className="flex min-h-12 w-full shrink-0 cursor-pointer items-center gap-3 rounded-[22px] bg-duet-black px-4 font-semibold text-[16px] text-duet-on-black transition-transform duration-[var(--duet-dur-tap)] hover:brightness-110 active:scale-[0.98] focus-visible:outline-none focus-visible:ring-3 focus-visible:ring-duet-violet/40"
            onClick={handleNewChat}
            type="button"
          >
            <IconMessagePlus size={20} stroke={1.9} />
            New Chat
          </button>

          <p
            aria-hidden
            className="type-label mt-4 px-3 pb-1 font-medium text-duet-ink-2"
          >
            Chat history
          </p>

          <div className="flex min-h-0 flex-1 flex-col">
            <div
              className="min-h-0 flex-1 overflow-y-auto overscroll-contain"
              data-testid="drawer-channels"
            >
              {bot === undefined || list.isPending ? null : list.error ? (
                <p className="type-sub px-3 py-2 text-duet-red" role="alert">
                  Couldn't load your chat history. Reload the page.
                </p>
              ) : history.length === 0 ? (
                <p className="type-sub px-3 py-2 text-duet-ink-3">
                  No chats yet. Start one above.
                </p>
              ) : (
                <ul aria-label="Chat history" className="flex flex-col gap-0.5">
                  {history.map((conversation) => (
                    <li
                      className="group flex items-center gap-1"
                      key={conversation.id}
                    >
                      <HistoryLink
                        botName={bot.name}
                        className="min-w-0 flex-1"
                        conversation={conversation}
                        isPrimary={conversation.id === everythingId}
                        onOpen={close}
                      />
                      {conversation.id !== everythingId ? (
                        <button
                          aria-label="Delete chat"
                          className="grid size-9 shrink-0 cursor-pointer place-items-center rounded-full text-duet-ink-3 opacity-80 transition-colors hover:bg-duet-tile hover:text-duet-red focus-visible:opacity-100 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-duet-violet/40 disabled:opacity-40"
                          disabled={deleteChannel.isPending}
                          onClick={(event) => {
                            event.preventDefault();
                            event.stopPropagation();
                            deleteChannel.mutate(conversation.id, {
                              onSuccess: () => {
                                void queryClient.invalidateQueries({
                                  queryKey: ["duet-channels"],
                                });
                              },
                            });
                          }}
                          type="button"
                        >
                          <IconTrash size={16} stroke={1.8} />
                        </button>
                      ) : null}
                    </li>
                  ))}
                </ul>
              )}
            </div>

            {away.length > 0 ? (
              <>
                <h2 className="mt-1 shrink-0">
                  <button
                    aria-controls={archived.id}
                    aria-expanded={archived.open}
                    className={ROW}
                    onClick={archived.toggle}
                    type="button"
                  >
                    <IconArchive />
                    Archived
                    <IconChevronRight
                      aria-hidden
                      className={cn(
                        "ml-auto transition-transform motion-reduce:transition-none",
                        archived.open && "rotate-90",
                      )}
                    />
                  </button>
                </h2>
                <div
                  className="max-h-40 min-h-0 shrink overflow-y-auto overscroll-contain"
                  hidden={!archived.open}
                  id={archived.id}
                >
                  <ul aria-label="Archived chats" className="flex flex-col">
                    {away.map((channel) => (
                      <li className="flex items-center gap-1" key={channel.id}>
                        <HistoryLink
                          botName={bot?.name ?? "OpenDuet"}
                          className="min-w-0 flex-1"
                          conversation={channel}
                          isPrimary={false}
                          onOpen={close}
                        />
                        <button
                          aria-label={`Restore ${channel.name}`}
                          className="type-label shrink-0 rounded-full px-3 py-1.5 font-semibold text-duet-ink-2 outline-none transition-colors hover:bg-duet-tile focus-visible:ring-3 focus-visible:ring-duet-violet/40 disabled:opacity-50"
                          disabled={
                            unarchive.isPending &&
                            unarchive.variables?.id === channel.id
                          }
                          onClick={() =>
                            unarchive.mutate({
                              id: channel.id,
                              archived: false,
                            })
                          }
                          type="button"
                        >
                          Restore
                        </button>
                      </li>
                    ))}
                  </ul>
                </div>
              </>
            ) : null}
          </div>

          <div className="mt-2 flex shrink-0 flex-col border-duet-hair border-t pt-2">
            <h2>
              <button
                aria-controls={manage.id}
                aria-expanded={manage.open}
                className={ROW}
                onClick={manage.toggle}
                type="button"
              >
                <DuetIcon
                  className={cn(
                    "transition-transform motion-reduce:transition-none",
                    manage.open && "rotate-90",
                  )}
                  name="chevronRight"
                  size={22}
                />
                Manage
              </button>
            </h2>
            <div className="flex flex-col" hidden={!manage.open} id={manage.id}>
              {MANAGE_PAGES.map((page) => (
                <Link
                  activeProps={{ className: "bg-duet-tile" }}
                  className={ROW}
                  key={page.label}
                  onClick={close}
                  to={page.to}
                >
                  <RowIcon name={page.icon} />
                  {page.label}
                  {page.badge}
                </Link>
              ))}
            </div>
            <Link
              activeProps={{ className: "bg-duet-tile" }}
              className={ROW}
              onClick={close}
              to="/settings"
            >
              <RowIcon name="settings" />
              Settings
            </Link>
          </div>
        </nav>
      </SheetContent>
    </Sheet>
  );
}

/** One conversation row in the drawer's chat history. */
function HistoryLink({
  conversation,
  botName,
  isPrimary,
  onOpen,
  className,
}: {
  conversation: DuetChannel;
  botName: string;
  isPrimary: boolean;
  onOpen: () => void;
  className?: string;
}) {
  const agentId =
    conversation.agentIds.length === 1 ? conversation.agentIds[0] : undefined;
  const said = conversation.lastMessageAt !== null;
  const row = useRef<HTMLSpanElement>(null);
  const hasCustomName =
    conversation.dressed &&
    Boolean(conversation.name?.trim()) &&
    conversation.name !== botName;
  const wanted = Boolean(
    !hasCustomName && !conversation.summary && conversation.threadId && agentId && said,
  );
  const onScreen = useOnScreen(row, wanted);
  const first = useQuery({
    ...firstMessageQueryOptions(
      conversation.threadId ?? "",
      agentId ?? "",
      said,
    ),
    enabled: wanted && onScreen,
  });
  const computed = hasCustomName
    ? conversation.name
    : conversationTitle({
        summary: conversation.summary,
        firstMessage: first.data,
        lastMessage: conversation.lastMessage,
      });
  const title = isPrimary && computed === "New conversation" ? "Main Chat" : computed;

  if (isPrimary) {
    return (
      <Link
        activeOptions={{ exact: true }}
        activeProps={{ className: "bg-duet-tile" }}
        className={cn(ROW, "min-h-11 pl-3", className)}
        onClick={onOpen}
        to="/"
      >
        <span
          className="block min-w-0 flex-1 truncate font-normal text-[16px] text-duet-ink"
          ref={row}
        >
          {title}
        </span>
      </Link>
    );
  }

  return (
    <Link
      activeProps={{ className: "bg-duet-tile" }}
      className={cn(ROW, "min-h-11 pl-3", className)}
      onClick={onOpen}
      params={{ channelId: conversation.id }}
      to="/channel/$channelId"
    >
      <span
        className="block min-w-0 flex-1 truncate font-normal text-[16px] text-duet-ink"
        ref={row}
      >
        {title}
      </span>
    </Link>
  );
}
