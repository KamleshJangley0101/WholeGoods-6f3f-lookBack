package com.jlg.gateway.wholegoods.configuration;

import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Configuration;


@Configuration
@ConfigurationProperties(prefix="web.user.config")
public class WholeGoodsUserConfig implements InitializingBean
{
	protected static final	Logger		LOG		= LoggerFactory.getLogger(WholeGoodsUserConfig.class);

	public static class User {
		protected	String		username	= null;
		protected	String		password	= null;
		protected	String[]	roles		= null;
		protected	String	    email		= null;

		public String	getUsername()								{ return username; }
		public void		setUsername(String username)				{ this.username = username; }

		public String	getPassword()								{ return password; }
		public void		setPassword(String password)				{ this.password = password; }

		public String[]	getRoles()									{ return roles; }
		public void		setRoles(String[] roles)					{ this.roles = roles; }

		public String	getEmail()									{ return email; }
		public void		setEmail(String email)	    				{ this.email = email; }

		public boolean	isValid() {
			return	username != null && username.length() > 0 && password != null && password.length() > 0 && roles != null && roles.length > 0;
		}

		public String	toString() {
			StringBuilder	builder	= new StringBuilder();
			builder.append(String.format("{username: %s, password: \"*******\", roles [", username ));
			if ( roles != null && roles.length > 0 ) {
				String	delim	= null;
				for (String role : roles) {
					if (delim != null) { builder.append(delim); }
					builder.append(role);
					if (delim == null) { delim = ", "; }
				}
			}
			builder.append(String.format("], email: %s}", email));
			return builder.toString();
		}
	}

	protected Map<String,User>	userMap;

	public Map<String,User>		getUserMap()					{ return userMap; }
	public void		setUserMap(Map<String,User> userMap)		{ this.userMap = userMap; }

	public Set<String>	getUsernames()							{ return userMap == null ? null : userMap.keySet(); }
	public User 		get(String username)					{ return userMap == null ? null : userMap.get(username); }

	@Override
	public void afterPropertiesSet()
	{
		if (userMap != null) {
			for (String user : userMap.keySet()) {
				// Force the username to match the map key to simplify lookup by username
				userMap.get(user).setUsername(user);
			}
		}
		
		LOG.info("UserConfig contains: {}", toString() );
	}

	public String toString() {
		StringBuilder	builder	= new StringBuilder();
		builder.append("{");
		if (userMap != null) {
			String	delim	= null;
			for (String user : userMap.keySet()) {
				if (delim != null) { builder.append(delim); }
				builder.append(String.format("%s: %s", user, userMap.get(user).toString()));
				if (delim == null) { delim = ", "; }
			}
		}
		builder.append("}");
		return builder.toString();
	}
}