# Manager selection on SM-S948Q / BZK6 (2026-12-20)

The phone had both the standard KernelSU-Next manager 33764 (UAPI 7) and the
spoofed manager 33355 (UAPI 5) installed. With the prior pinned daemon, a
DFRoot run choosing standard UAPI 7 loaded driver 33763 but the kernel crowned
the spoofed UAPI 5 app. The latter reported that manager UAPI 5 was too old;
the standard app reported KernelSU was not installed.

The first experimental build loaded a manager-pinned LKM before the original
`ksud late-load`. This selected the standard manager, but broke the daemon's
required pre-load staging order. That build was replaced. The final patched
daemon passes `manager_pkg` during its own `late-load` module insertion.

For final DFRoot 4.7-fork.9 (416), boot ID
`a24db5ea-f035-478e-82f9-852e62aa47e6`, the selected backend was
KernelSU-Next UAPI 7. A single tap produced `ksud start: SUCCESS` in the DFRoot
log. `su -c id` returned UID 0, `ksud debug info` reported driver 33763 /
UAPI 7, and SELinux remained Enforcing. The standard manager showed
**Working**, while the spoofed UAPI 5 manager showed **Not installed**. The
boot ID remained unchanged throughout this final run.

The UAPI 5 manager-selection daemon and LKM built successfully and passed the
archive integrity test. Their selected-manager behavior has not been tested on
this phone after the change. No firmware, boot partition, or permanent kernel
image was modified.

## Completed manager matrix

All three installed manager choices were subsequently tested from separate
clean kernel boots on SM-S948Q / S948QOPS1BZK6. Each DFRoot run returned
`ksud start: SUCCESS`, `su -c id` returned UID 0, and SELinux was Enforcing.

| Choice | Boot ID | Live driver | Selected manager UI |
| --- | --- | --- | --- |
| KernelSU-Next UAPI 7 | `a24db5ea-f035-478e-82f9-852e62aa47e6` | 33763 / UAPI 7 | Working |
| Spoofed KernelSU-Next UAPI 5 | `224eb5a2-d1e7-45f9-bd0a-5aab429d6418` | 33390 / UAPI 5 | Working; standard Next showed Not installed |
| KernelSU | `b25f56b9-3bb3-4f8c-b05a-4a044a7b80e5` | 32769 / UAPI 7 | Working |

Version 4.7-fork.10 (417) adds a signature-protected content provider that
stages TimerRoot's chosen manager, matching pinned daemon, and bootstrap in
DFRoot's own device-protected storage without invoking DFRoot's exploit.
TimerRoot used the provider on-device and the resulting manager preference and
daemon hashes were checked for all three choices. The provider does not
change the running kernel driver; a full reboot is still required to switch.

After the TimerRoot matrix, version 4.7-fork.10 was also run from a clean boot
(`62037c7e-bffc-4409-abe2-05bcfd1a70d3`) with Next UAPI 7 selected.
`ksud start: SUCCESS`, UID 0, driver 33763 / UAPI 7, SELinux Enforcing, and
the standard manager's Working state were confirmed. Both apps were left
selecting standard Next UAPI 7.

After the final TimerRoot 0.61.10 trials, the phone was rebooted once more
and DFRoot 4.7-fork.10 reproduced the same result on boot
`402065f6-21d3-412b-a6a6-1c1197f7e88a`. This is the final phone state.
