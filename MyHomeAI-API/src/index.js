export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (request.method === "GET" && url.pathname === "/") {
      return new Response("My Home AI Design FREE API is Running!", { status: 200 });
    }

    if (request.method !== "POST" || url.pathname !== "/generate") {
      return new Response("Not Found", { status: 404 });
    }

    try {
      const incoming = await request.formData();
      const imageFile = incoming.get("image");
      const prompt = (incoming.get("prompt") || "Redesign this room in a luxury modern interior style.").toString();

      if (!imageFile || typeof imageFile === "string") {
        return Response.json({ error: "Image file is required." }, { status: 400 });
      }

      const form = new FormData();
      form.append("prompt", prompt);
      form.append("input_image_0", imageFile, "source.jpg");
      form.append("width", "768");
      form.append("height", "1024");

      const serialized = new Response(form);
      const resp = await env.AI.run("@cf/black-forest-labs/flux-2-klein-4b", {
        multipart: {
          body: serialized.body,
          contentType: serialized.headers.get("content-type"),
        },
      });

      if (!resp || !resp.image) {
        return Response.json({ error: "No image returned from Workers AI." }, { status: 502 });
      }

      return Response.json({ imageBase64: resp.image }, { status: 200 });
    } catch (err) {
      return Response.json({ error: err.message || "AI generation failed." }, { status: 500 });
    }
  }
};