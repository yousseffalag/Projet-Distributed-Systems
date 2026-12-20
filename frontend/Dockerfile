FROM node:22-alpine

WORKDIR /app
COPY package*.json ./
RUN npm ci --no-audit --no-fund
COPY . .

EXPOSE 4200
CMD ["npm", "start", "--", "--host", "0.0.0.0"]
