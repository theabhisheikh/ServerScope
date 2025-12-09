### 🎯 Why we built ServerScope (real-world agenda)

Most outages and weird bugs come down to one question:

> “What changed between when it was working and now?”

ServerScope is built to answer exactly that, with **hard data** instead of guesses.

- It keeps a **snapshot of all packages** on every capture:
  - Full RPM name, version, release, arch.
  - Saved in PostgreSQL with a capture ID and timestamps.
- It lets you **compare two captures** and see:
  - Packages that were **added**.
  - Packages that were **removed**.
  - Packages that were **upgraded or downgraded**.
- It stores the full server state around that change:
  - OS & kernel.
  - CPU, memory, load, uptime.
  - Volumes & usage.
  - Network-related data.

That means when a client calls and says:

> “We did a small change… now nothing works.”

You can:

1. Open ServerScope.
2. Choose the last **good** capture.
3. Choose the **broken** capture.
4. Let ServerScope show you **exactly what’s different**.

No more:

- Grepping through long logs.
- Scrolling back through shell history.
- Hoping someone remembers which RPMs were installed.

In multi-server environments, this becomes even more powerful:

- Capture all servers for a customer.
- Compare package sets and versions between servers.
- Spot configuration drift and “one machine is different” problems in seconds.

ServerScope isn’t just monitoring;  
it’s a **source of truth for how each server looked at any point in time** – and how it changed.

