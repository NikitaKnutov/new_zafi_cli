# Deploy zafiran-client

Deployment is handled by GitHub Actions. The server only receives a built Spring Boot jar and restarts `zafiran-client.service`.

## Server layout

```text
/opt/zafiran-client/
  current.jar
  previous.jar
  deploy.sh
  releases/
    zafiran-client-<commit-sha>.jar
```

`current.jar` is the active release symlink. `previous.jar` is used for automatic rollback when the service fails to restart.

## One-time server setup

Create a deploy user and application directory:

```bash
sudo useradd --system --create-home --shell /bin/bash deploy
sudo mkdir -p /opt/zafiran-client/releases
sudo chown -R deploy:deploy /opt/zafiran-client
```

Install the deploy user's SSH public key:

```bash
sudo mkdir -p /home/deploy/.ssh
sudo nano /home/deploy/.ssh/authorized_keys
sudo chown -R deploy:deploy /home/deploy/.ssh
sudo chmod 700 /home/deploy/.ssh
sudo chmod 600 /home/deploy/.ssh/authorized_keys
```

Allow only the required service commands without a password:

```bash
sudo visudo -f /etc/sudoers.d/zafiran-deploy
```

```sudoers
deploy ALL=(root) NOPASSWD: /usr/bin/systemctl restart zafiran-client.service, /usr/bin/systemctl is-active --quiet zafiran-client.service, /usr/bin/systemctl status zafiran-client.service --no-pager, /bin/systemctl restart zafiran-client.service, /bin/systemctl is-active --quiet zafiran-client.service, /bin/systemctl status zafiran-client.service --no-pager
```

Make sure the service starts the symlink:

```ini
[Unit]
Description=Zafiran Client
After=network.target

[Service]
User=deploy
WorkingDirectory=/opt/zafiran-client
ExecStart=/usr/bin/java -jar /opt/zafiran-client/current.jar
Restart=on-failure
SuccessExitStatus=143

[Install]
WantedBy=multi-user.target
```

Then reload systemd:

```bash
sudo systemctl daemon-reload
sudo systemctl enable zafiran-client.service
```

## GitHub secrets

Configure these repository secrets:

```text
DEPLOY_HOST      server host or IP
DEPLOY_USER      deploy
DEPLOY_SSH_KEY   private key matching /home/deploy/.ssh/authorized_keys
DEPLOY_PORT      optional, defaults to 22
```

## Deploy flow

On every push to `main`, or manual `workflow_dispatch`, GitHub Actions:

1. runs `mvn -B test package`;
2. uploads the jar to `/opt/zafiran-client/releases/zafiran-client-<sha>.jar`;
3. uploads `deploy/deploy.sh`;
4. switches `/opt/zafiran-client/current.jar`;
5. restarts `zafiran-client.service`;
6. rolls back the symlink if restart or health check fails.

## Manual rollback

```bash
sudo -u deploy ln -sfn "$(readlink /opt/zafiran-client/previous.jar)" /opt/zafiran-client/current.jar
sudo systemctl restart zafiran-client.service
```
