import { IconPlus } from "@tabler/icons-react";
import { useMutation } from "@tanstack/react-query";
import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { Segmented } from "@/components/duet/kit";
import { PageShell } from "@/components/layout/page-shell";
import { RoutinesList } from "@/components/routines/routines-list";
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
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { client } from "@/lib/client";
import { routineKeys } from "@/lib/routines/queries";
import { queryClient } from "@/query-client";

export const Route = createFileRoute("/_authed/_app/routines")({
  component: RoutinesPage,
});

const SCHEDULE_PRESETS = [
  { value: "every-30m", label: "30m", cron: "*/30 * * * *", text: "Every 30 minutes" },
  { value: "hourly", label: "1h", cron: "0 * * * *", text: "Every hour" },
  { value: "daily-9", label: "Daily 9am", cron: "0 9 * * *", text: "Every day at 9:00 AM" },
  { value: "weekdays-9", label: "Weekdays", cron: "0 9 * * 1-5", text: "Weekdays at 9:00 AM" },
] as const;

function RoutinesPage() {
  const [open, setOpen] = useState(false);
  const [preset, setPreset] = useState<string>("daily-9");
  const [customSchedule, setCustomSchedule] = useState("");
  const [instruction, setInstruction] = useState("");
  const [error, setError] = useState<string | null>(null);

  const createRoutine = useMutation({
    mutationFn: async () => {
      const chosen = SCHEDULE_PRESETS.find((p) => p.value === preset);
      return client("/api/routines", {
        method: "POST",
        body: {
          schedule: customSchedule.trim() || chosen?.text || "Daily at 9:00 AM",
          cron: chosen?.cron ?? "0 9 * * *",
          instruction: instruction.trim(),
        },
        fallback: "Could not create routine",
      });
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: routineKeys.all });
      setOpen(false);
      setInstruction("");
      setCustomSchedule("");
      setError(null);
    },
    onError: (err: Error) => setError(err.message),
  });

  return (
    <PageShell
      action={
        <Button onClick={() => setOpen(true)} size="sm" type="button" variant="outline">
          <IconPlus />
          New routine
        </Button>
      }
      description="What OpenDuet runs on a schedule in the background on your device. Create one here or ask in chat."
      title="Routines"
    >
      <RoutinesList />
      <Dialog onOpenChange={setOpen} open={open}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>New routine</DialogTitle>
            <DialogDescription>
              Schedule a recurring instruction that runs directly on your device.
            </DialogDescription>
          </DialogHeader>
          <DialogBody className="flex flex-col gap-3">
            <div>
              <Label className="mb-1.5 block text-xs text-muted-foreground">
                Schedule preset
              </Label>
              <Segmented
                label="Schedule preset"
                onChange={setPreset}
                options={SCHEDULE_PRESETS.map((p) => ({
                  value: p.value,
                  label: p.label,
                }))}
                value={preset}
              />
            </div>
            <div>
              <Label className="mb-1 block text-xs text-muted-foreground" htmlFor="routine-schedule">
                Label (optional)
              </Label>
              <Input
                id="routine-schedule"
                onChange={(e) => setCustomSchedule(e.target.value)}
                placeholder="Every morning at 9:00 AM"
                value={customSchedule}
              />
            </div>
            <div>
              <Label className="mb-1 block text-xs text-muted-foreground" htmlFor="routine-instruction">
                Instruction
              </Label>
              <Textarea
                id="routine-instruction"
                onChange={(e) => setInstruction(e.target.value)}
                placeholder="Check Hacker News front page and summarize top 3 AI stories."
                value={instruction}
              />
            </div>
            {error ? (
              <p className="text-destructive text-xs" role="alert">
                {error}
              </p>
            ) : null}
          </DialogBody>
          <DialogFooter>
            <Button onClick={() => setOpen(false)} type="button" variant="ghost">
              Cancel
            </Button>
            <Button
              disabled={createRoutine.isPending || !instruction.trim()}
              onClick={() => createRoutine.mutate()}
              type="button"
            >
              {createRoutine.isPending ? "Creating…" : "Create routine"}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageShell>
  );
}
