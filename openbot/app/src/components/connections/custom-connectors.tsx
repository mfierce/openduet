import {
  IconCheck,
  IconPlug,
  IconPlus,
  IconTrash,
} from "@tabler/icons-react";
import { useMutation, useQuery } from "@tanstack/react-query";
import { useState } from "react";
import { Segmented } from "@/components/duet/kit";
import { PageRows, PageSection } from "@/components/layout/page-shell";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogBody,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import {
  Item,
  ItemActions,
  ItemContent,
  ItemDescription,
  ItemMedia,
  ItemTitle,
} from "@/components/ui/item";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import { client } from "@/lib/client";
import { queryClient } from "@/query-client";

export type ConnectorKind = "mcp" | "rest" | "github" | "notion";

export type LocalConnector = {
  id: string;
  kind: ConnectorKind;
  name: string;
  endpoint: string;
  hasToken: boolean;
  toolCount: number;
  tools: string[];
  status: "connected" | "error";
  lastTestedAt: string | null;
};

const CONNECTORS_KEY = ["openduet", "connectors"] as const;

const KIND_OPTIONS: readonly { value: ConnectorKind; label: string }[] = [
  { value: "mcp", label: "MCP" },
  { value: "rest", label: "REST API" },
  { value: "github", label: "GitHub" },
  { value: "notion", label: "Notion" },
];

export function CustomConnectors() {
  const { data, isPending } = useQuery({
    queryKey: CONNECTORS_KEY,
    queryFn: async (): Promise<LocalConnector[]> => {
      const response = await client("/api/openduet/connectors", {
        fallback: "Could not load device connections",
      });
      const json = (await response.json()) as { connectors?: LocalConnector[] };
      return json.connectors ?? [];
    },
  });

  const [open, setOpen] = useState(false);
  const [kind, setKind] = useState<ConnectorKind>("mcp");
  const [name, setName] = useState("");
  const [endpoint, setEndpoint] = useState("");
  const [token, setToken] = useState("");
  const [formError, setFormError] = useState<string | null>(null);
  const [testResult, setTestResult] = useState<Record<string, string>>({});

  const addMutation = useMutation({
    mutationFn: async () => {
      const defaultEndpoint =
        kind === "github"
          ? "https://api.github.com"
          : kind === "notion"
            ? "https://api.notion.com/v1"
            : endpoint.trim();
      const response = await client("/api/openduet/connectors", {
        method: "POST",
        body: {
          kind,
          name: name.trim() || kind.toUpperCase(),
          endpoint: defaultEndpoint,
          token: token.trim(),
        },
        fallback: "Could not add connection",
      });
      return response.json();
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: CONNECTORS_KEY });
      void queryClient.invalidateQueries({ queryKey: ["plugins"] });
      setOpen(false);
      setName("");
      setEndpoint("");
      setToken("");
      setFormError(null);
    },
    onError: (err: Error) => {
      setFormError(err.message);
    },
  });

  const removeMutation = useMutation({
    mutationFn: async (id: string) =>
      client(`/api/openduet/connectors/${encodeURIComponent(id)}`, {
        method: "DELETE",
        fallback: "Could not remove connection",
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: CONNECTORS_KEY });
      void queryClient.invalidateQueries({ queryKey: ["plugins"] });
    },
  });

  const testMutation = useMutation({
    mutationFn: async (id: string) => {
      const response = await client(
        `/api/openduet/connectors/${encodeURIComponent(id)}/test`,
        {
          method: "POST",
          fallback: "Could not test connection",
        },
      );
      return response.json() as Promise<{ ok: boolean; message: string }>;
    },
    onSuccess: (res, id) => {
      setTestResult((prev) => ({ ...prev, [id]: res.message }));
      void queryClient.invalidateQueries({ queryKey: CONNECTORS_KEY });
    },
  });

  const connectors = data ?? [];

  return (
    <PageSection
      action={
        <Button onClick={() => setOpen(true)} size="sm" type="button" variant="outline">
          <IconPlus />
          Add connection
        </Button>
      }
      description="Connect MCP servers, REST APIs, GitHub, or Notion directly from your phone."
      title="On-device integrations"
    >
      {isPending ? null : connectors.length === 0 ? (
        <p className="mt-4 text-sm text-muted-foreground">
          No external connectors configured yet. Tap Add connection to link an MCP endpoint, REST API, GitHub, or Notion token.
        </p>
      ) : (
        <PageRows>
          {connectors.map((conn, idx) => (
            <div key={conn.id}>
              {idx > 0 ? <Separator /> : null}
              <Item size="sm">
                <ItemMedia variant="icon">
                  <IconPlug />
                </ItemMedia>
                <ItemContent>
                  <ItemTitle className="flex items-center gap-2">
                    {conn.name}
                    <span className="inline-flex items-center gap-1 rounded-full bg-muted px-2 py-0.5 text-[11px] font-medium">
                      <IconCheck className="size-3 text-emerald-600 dark:text-emerald-400" />
                      {conn.toolCount} tool{conn.toolCount === 1 ? "" : "s"}
                    </span>
                  </ItemTitle>
                  <ItemDescription className="truncate">
                    {conn.kind.toUpperCase()} · {conn.endpoint}
                    {testResult[conn.id] ? ` · ${testResult[conn.id]}` : ""}
                  </ItemDescription>
                </ItemContent>
                <ItemActions>
                  <Button
                    disabled={testMutation.isPending}
                    onClick={() => testMutation.mutate(conn.id)}
                    size="sm"
                    type="button"
                    variant="ghost"
                  >
                    Test
                  </Button>
                  <Button
                    aria-label={`Remove ${conn.name}`}
                    disabled={removeMutation.isPending}
                    onClick={() => removeMutation.mutate(conn.id)}
                    size="sm"
                    type="button"
                    variant="ghost"
                  >
                    <IconTrash />
                  </Button>
                </ItemActions>
              </Item>
            </div>
          ))}
        </PageRows>
      )}

      <Dialog onOpenChange={setOpen} open={open}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Add connection</DialogTitle>
            <DialogDescription>
              Credentials stay encrypted inside your phone and are never sent to third-party brokers.
            </DialogDescription>
          </DialogHeader>
          <DialogBody className="flex flex-col gap-3">
            <div>
              <Label className="mb-1.5 block text-xs text-muted-foreground">
                Type
              </Label>
              <Segmented
                label="Connection type"
                onChange={(value) => {
                  setKind(value);
                  setFormError(null);
                }}
                options={KIND_OPTIONS}
                value={kind}
              />
            </div>

            <div>
              <Label className="mb-1 block text-xs text-muted-foreground" htmlFor="conn-name">
                Name
              </Label>
              <Input
                id="conn-name"
                onChange={(e) => setName(e.target.value)}
                placeholder={
                  kind === "github"
                    ? "GitHub Personal"
                    : kind === "notion"
                      ? "Notion Workspace"
                      : "My MCP Tool Server"
                }
                value={name}
              />
            </div>

            {kind === "mcp" || kind === "rest" ? (
              <div>
                <Label className="mb-1 block text-xs text-muted-foreground" htmlFor="conn-url">
                  {kind === "mcp" ? "MCP JSON-RPC URL" : "Base Endpoint URL"}
                </Label>
                <Input
                  id="conn-url"
                  onChange={(e) => setEndpoint(e.target.value)}
                  placeholder="https://example.com/mcp"
                  value={endpoint}
                />
              </div>
            ) : null}

            <div>
              <Label className="mb-1 block text-xs text-muted-foreground" htmlFor="conn-token">
                {kind === "github"
                  ? "GitHub Personal Access Token"
                  : kind === "notion"
                    ? "Notion Integration Secret"
                    : "Bearer Token (optional)"}
              </Label>
              <Input
                id="conn-token"
                onChange={(e) => setToken(e.target.value)}
                placeholder={kind === "github" ? "github_pat_..." : "Paste token"}
                type="password"
                value={token}
              />
            </div>

            {formError ? (
              <p className="text-destructive text-xs" role="alert">
                {formError}
              </p>
            ) : null}
          </DialogBody>
          <DialogFooter>
            <Button onClick={() => setOpen(false)} type="button" variant="ghost">
              Cancel
            </Button>
            <Button
              disabled={
                addMutation.isPending ||
                ((kind === "mcp" || kind === "rest") && !endpoint.trim()) ||
                ((kind === "github" || kind === "notion") && !token.trim())
              }
              onClick={() => addMutation.mutate()}
              type="button"
            >
              {addMutation.isPending ? "Connecting…" : "Connect"}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageSection>
  );
}
