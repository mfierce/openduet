import { useMutation, useQuery } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { Segmented } from "@/components/duet/kit";
import { PageRows, PageSection } from "@/components/layout/page-shell";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Item, ItemActions, ItemContent, ItemDescription, ItemTitle } from "@/components/ui/item";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import { Switch } from "@/components/ui/switch";
import { client } from "@/lib/client";
import { queryClient } from "@/query-client";

export type ProviderWireFormat = "openai" | "anthropic" | "gemini";

export type ProviderEntry = {
  id: string;
  label: string;
  baseUrl: string;
  apiKeyMasked: string;
  hasKey: boolean;
  model: string;
  wireFormat: ProviderWireFormat;
  enabled: boolean;
};

export type ProviderSettingsPayload = {
  activeId: string;
  failoverEnabled: boolean;
  maxRetries: number;
  timeoutSeconds: number;
  providers: ProviderEntry[];
};

const QUERY_KEY = ["openduet", "providers"] as const;

const WIRE_FORMAT_OPTIONS: readonly { value: ProviderWireFormat; label: string }[] = [
  { value: "openai", label: "OpenAI API" },
  { value: "anthropic", label: "Anthropic" },
  { value: "gemini", label: "Gemini" },
];

export function ProviderSettings() {
  const { data, isPending, error } = useQuery({
    queryKey: QUERY_KEY,
    queryFn: async (): Promise<ProviderSettingsPayload> => {
      const response = await client("/api/openduet/providers", {
        fallback: "Could not load AI provider settings",
      });
      return response.json();
    },
  });

  const [selectedId, setSelectedId] = useState<string>("");
  const [label, setLabel] = useState("");
  const [baseUrl, setBaseUrl] = useState("");
  const [apiKeyDraft, setApiKeyDraft] = useState("");
  const [model, setModel] = useState("");
  const [wireFormat, setWireFormat] = useState<ProviderWireFormat>("openai");
  const [failoverEnabled, setFailoverEnabled] = useState(true);
  const [maxRetries, setMaxRetries] = useState(5);
  const [savedNotice, setSavedNotice] = useState<string | null>(null);
  const [testNotice, setTestNotice] = useState<{
    ok: boolean;
    text: string;
  } | null>(null);

  useEffect(() => {
    if (!data) return;
    const id = selectedId && data.providers.some((p) => p.id === selectedId)
      ? selectedId
      : data.activeId;
    setSelectedId(id);
    setFailoverEnabled(data.failoverEnabled);
    setMaxRetries(data.maxRetries);
    const active = data.providers.find((p) => p.id === id);
    if (active) {
      setLabel(active.label);
      setBaseUrl(active.baseUrl);
      setModel(active.model);
      setWireFormat(active.wireFormat);
      setApiKeyDraft("");
    }
  }, [data]);

  const selectPreset = (id: string) => {
    setSelectedId(id);
    setSavedNotice(null);
    setTestNotice(null);
    const chosen = data?.providers.find((p) => p.id === id);
    if (chosen) {
      setLabel(chosen.label);
      setBaseUrl(chosen.baseUrl);
      setModel(chosen.model);
      setWireFormat(chosen.wireFormat);
      setApiKeyDraft("");
    }
  };

  const saveMutation = useMutation({
    mutationFn: async () => {
      const response = await client("/api/openduet/providers", {
        method: "PUT",
        body: {
          activeId: selectedId,
          failoverEnabled,
          maxRetries,
          provider: {
            id: selectedId,
            label: label.trim() || selectedId,
            baseUrl: baseUrl.trim(),
            ...(apiKeyDraft.trim() ? { apiKey: apiKeyDraft.trim() } : {}),
            model: model.trim(),
            wireFormat,
            enabled: true,
          },
        },
        fallback: "Could not save AI provider settings",
      });
      return response.json() as Promise<ProviderSettingsPayload>;
    },
    onSuccess: (updated) => {
      queryClient.setQueryData(QUERY_KEY, updated);
      setApiKeyDraft("");
      setSavedNotice("Saved on device");
    },
    onError: (err: Error) => {
      setSavedNotice(err.message);
    },
  });

  const testMutation = useMutation({
    mutationFn: async () => {
      const response = await client("/api/openduet/providers/test", {
        method: "POST",
        body: {
          id: selectedId,
          baseUrl: baseUrl.trim(),
          ...(apiKeyDraft.trim() ? { apiKey: apiKeyDraft.trim() } : {}),
          model: model.trim(),
          wireFormat,
        },
        fallback: "Connection test failed",
      });
      return response.json() as Promise<{
        ok: boolean;
        latencyMs?: number;
        reply?: string;
        error?: string;
      }>;
    },
    onSuccess: (res) => {
      if (res.ok) {
        setTestNotice({
          ok: true,
          text: `Connected (${res.latencyMs ?? 0}ms): ${res.reply ?? "Ready"}`,
        });
      } else {
        setTestNotice({
          ok: false,
          text: res.error ?? "Connection test failed",
        });
      }
    },
    onError: (err: Error) => {
      setTestNotice({ ok: false, text: err.message });
    },
  });

  const activeEntry = data?.providers.find((p) => p.id === selectedId);
  const presetOptions = (data?.providers ?? []).map((p) => ({
    value: p.id,
    label: p.label,
  }));

  return (
    <PageSection
      description="Runs directly from this phone to your chosen model API with no external server required."
      title="AI model & providers"
    >
      {isPending ? null : error ? (
        <p className="mt-4 text-destructive text-sm" role="alert">
          Couldn't load provider settings.
        </p>
      ) : (
        <PageRows className="p-4">
          {presetOptions.length > 0 ? (
            <div className="mb-4">
              <Label className="mb-2 block text-xs text-muted-foreground">
                Active provider
              </Label>
              <Segmented
                label="Active provider"
                onChange={selectPreset}
                options={presetOptions}
                value={selectedId}
              />
            </div>
          ) : null}

          <div className="flex flex-col gap-3">
            <div>
              <Label className="mb-1 block text-xs text-muted-foreground" htmlFor="provider-url">
                API Base URL
              </Label>
              <Input
                id="provider-url"
                onChange={(e) => {
                  setBaseUrl(e.target.value);
                  setSavedNotice(null);
                }}
                placeholder="https://100milionseek.top/v1"
                value={baseUrl}
              />
            </div>

            <div>
              <Label className="mb-1 block text-xs text-muted-foreground" htmlFor="provider-model">
                Model ID
              </Label>
              <Input
                id="provider-model"
                onChange={(e) => {
                  setModel(e.target.value);
                  setSavedNotice(null);
                }}
                placeholder="deepseek-v4.1-flash-free"
                value={model}
              />
            </div>

            <div>
              <Label className="mb-1 block text-xs text-muted-foreground" htmlFor="provider-key">
                API Key {activeEntry?.hasKey ? `(saved: ${activeEntry.apiKeyMasked})` : ""}
              </Label>
              <Input
                id="provider-key"
                onChange={(e) => {
                  setApiKeyDraft(e.target.value);
                  setSavedNotice(null);
                }}
                placeholder={activeEntry?.hasKey ? "Leave empty to keep saved key" : "Paste your API key"}
                type="password"
                value={apiKeyDraft}
              />
            </div>

            <div>
              <Label className="mb-2 block text-xs text-muted-foreground">
                API format
              </Label>
              <Segmented
                label="API format"
                onChange={(v) => {
                  setWireFormat(v);
                  setSavedNotice(null);
                }}
                options={WIRE_FORMAT_OPTIONS}
                value={wireFormat}
              />
            </div>
          </div>

          <Separator className="my-4" />

          <Item className="px-0 py-2" size="sm">
            <ItemContent>
              <ItemTitle>Automatic provider failover</ItemTitle>
              <ItemDescription>
                Fall back to backup endpoints automatically if the primary model rate-limits or times out.
              </ItemDescription>
            </ItemContent>
            <ItemActions>
              <Switch
                aria-label="Automatic provider failover"
                checked={failoverEnabled}
                onCheckedChange={(checked) => {
                  setFailoverEnabled(checked);
                  setSavedNotice(null);
                }}
              />
            </ItemActions>
          </Item>

          <Item className="px-0 py-2" size="sm">
            <ItemContent>
              <ItemTitle>Retry attempts on rate limit</ItemTitle>
              <ItemDescription>
                Uses exponential backoff with jitter and respects Retry-After headers.
              </ItemDescription>
            </ItemContent>
            <ItemActions>
              <Segmented
                label="Retry attempts"
                onChange={(val) => {
                  setMaxRetries(Number(val));
                  setSavedNotice(null);
                }}
                options={[
                  { value: "3", label: "3" },
                  { value: "5", label: "5" },
                  { value: "8", label: "8" },
                ]}
                value={String(maxRetries)}
              />
            </ItemActions>
          </Item>

          {testNotice ? (
            <p
              className={
                testNotice.ok
                  ? "mt-3 text-xs text-emerald-600 dark:text-emerald-400"
                  : "mt-3 text-destructive text-xs"
              }
              role="status"
            >
              {testNotice.text}
            </p>
          ) : null}

          <div className="mt-4 flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <Button
                disabled={testMutation.isPending || !baseUrl.trim() || !model.trim()}
                onClick={() => {
                  setTestNotice(null);
                  testMutation.mutate();
                }}
                size="sm"
                type="button"
                variant="outline"
              >
                {testMutation.isPending ? "Testing…" : "Test connection"}
              </Button>
              {savedNotice ? (
                <span className="text-muted-foreground text-xs">{savedNotice}</span>
              ) : null}
            </div>
            <Button
              disabled={saveMutation.isPending || !baseUrl.trim() || !model.trim()}
              onClick={() => {
                setSavedNotice(null);
                saveMutation.mutate();
              }}
              size="sm"
              type="button"
            >
              {saveMutation.isPending ? "Saving…" : "Save provider"}
            </Button>
          </div>
        </PageRows>
      )}
    </PageSection>
  );
}
