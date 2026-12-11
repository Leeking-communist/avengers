Group name: Avengers
Group members:Leeking 李雪健 2024904087
              Ricardo 李宇飞 2024904717
              Sky     谢楚天 2024903710

# Averngers - Bubble Tea Shop App

## Team

| Member | Name | Student ID | Gitee | Parts |
| :--- | :--- | :--- | :--- | :--- |
| A | [Leeking] | [2024904087] | [leeking-leo] | Drinks, toppings, customers, cup pricing rules, customer order history, MenuWebTest |
| B | [Sky] | [2024903710] | [XCT221919] | Orders, cups, unified errors, promotions, report, owner login, AI drink hint |
| C | [李宇飞] | [2024904717] | [yu_fei5] | CORS, Dockerfile, Nginx single-port compose, CI, bilingual frontend, requests.http, ReportWebTest |

## Run Locally (3 commands)

Copy `final-exam/docker-compose.yml` and `final-exam/init.sql` from the course repo into this folder (kept out of Git by `.gitignore`), then run:

```bash
export DEEPSEEK_API_KEY="optional_key_here"
docker compose -f docker-compose.yml -f docker-compose.api.yml up -d --build
- Backend tests and REST Client scenario verified.
- Full stack verified on Docker Compose (port 8088), Swagger UI, Metabase dashboard, and Gitea CI.
